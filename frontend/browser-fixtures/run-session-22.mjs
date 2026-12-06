import assert from 'node:assert/strict'
import { spawn } from 'node:child_process'
import { once } from 'node:events'
import { mkdtemp, readFile, rm } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { setTimeout as delay } from 'node:timers/promises'
import { createServer } from 'vite'

async function until(check, message) {
  for (let attempt = 0; attempt < 100; attempt += 1) {
    const value = await check()
    if (value) return value
    await delay(100)
  }
  throw new Error(message)
}

async function run(socket, url) {
  let nextId = 1
  const pending = new Map()
  socket.addEventListener('message', ({ data }) => {
    const { id, result, error, method, params } = JSON.parse(data)
    if (method === 'Runtime.exceptionThrown') console.error(params.exceptionDetails.exception?.description ?? params.exceptionDetails.text)
    pending.get(id)?.(result, error)
  })

  function command(method, params = {}) {
    const id = nextId++
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        pending.delete(id)
        reject(new Error(`Timed out: ${method}`))
      }, 5000)
      pending.set(id, (result, error) => {
        pending.delete(id)
        clearTimeout(timer)
        if (error) reject(new Error(error.message))
        else resolve(result)
      })
      socket.send(JSON.stringify({ id, method, params }))
    })
  }

  async function evaluate(expression) {
    const { result, exceptionDetails } = await command('Runtime.evaluate', { expression, returnByValue: true })
    if (exceptionDetails) throw new Error(result.description)
    return result.value
  }

  async function open(mode, width, ready) {
    await command('Emulation.setDeviceMetricsOverride', { width, height: 900, deviceScaleFactor: 1, mobile: false })
    await command('Page.navigate', { url: `${url}?mode=${mode}` })
    await until(async () => {
      try { return await evaluate(ready) } catch { return false }
    }, `Fixture did not render for ${mode} at ${width}px`)
    assert.equal(await evaluate('window.innerWidth'), width)
  }

  async function key(key, code, windowsVirtualKeyCode) {
    const params = { key, code, windowsVirtualKeyCode }
    await command('Input.dispatchKeyEvent', { ...params, type: 'rawKeyDown' })
    await command('Input.dispatchKeyEvent', { ...params, type: 'keyUp' })
  }

  await command('Runtime.enable')

  const enter = () => key('Enter', 'Enter', 13)
  const space = () => key(' ', 'Space', 32)
  const tab = () => key('Tab', 'Tab', 9)
  async function assertReflow() {
    const widths = await evaluate('[document.documentElement.scrollWidth, document.documentElement.clientWidth]')
    assert.equal(widths[0], widths[1], 'The page should not scroll horizontally')
  }
  const heading = title => until(() => evaluate(`document.querySelector('h1')?.textContent === ${JSON.stringify(title)}`), title)
  const chooseFile = name => evaluate(`(() => {
    const transfer = new DataTransfer()
    transfer.items.add(new File(['{}'], ${JSON.stringify(name)}, { type: 'application/json' }))
    const input = document.querySelector('input[type=file]')
    input.files = transfer.files
    input.dispatchEvent(new Event('change', { bubbles: true }))
  })()`)
  const submitImport = async () => {
    await evaluate("document.querySelector('input[type=file]').focus()")
    await tab()
    assert.equal(await evaluate('document.activeElement.textContent'), 'Import evidence')
    await space()
  }

  for (const width of [320, 1280]) {
    await open('shell', width, "document.querySelector('h1')?.textContent === 'Evidence queue'")
    await assertReflow()
    await evaluate("document.querySelector('.skip-link').focus()")
    await enter()
    await until(() => evaluate("document.activeElement?.id === 'main'"), 'Focus did not move to #main')
    await evaluate("document.querySelector('nav a').focus()")
    await tab()
    assert.equal(await evaluate('document.activeElement.textContent'), 'Findings')
    assert.equal(await evaluate('getComputedStyle(document.activeElement).outlineStyle'), 'solid')
    await enter()
    await heading('Findings')
    await until(() => evaluate("document.activeElement?.id === 'main'"), 'Focus did not move to #main')
    await evaluate("document.querySelector('nav a.active').focus()")
    await tab()
    await enter()
    await heading('Reports')
    await until(() => evaluate("document.activeElement?.id === 'main'"), 'Focus did not move to #main')
    assert.equal(await evaluate("document.querySelector('main [role=status]').textContent"), 'No reviewed reports are available.')
    assert.equal(await evaluate("document.querySelector('main a[download], main button') === null"), true)

    await open('workflow', width, "Boolean(document.querySelector('input[type=file]'))")
    assert.equal(await evaluate("document.querySelector('input[type=file]').labels[0].textContent"), 'Research JSON export')
    await chooseFile('fixture.json')
    await submitImport()
    await until(() => evaluate("Boolean(document.querySelector('[aria-label=\"Import receipt\"]'))"), 'Missing validated import receipt')
    await assertReflow()
    await evaluate("document.querySelector('select[name=disposition]').focus()")
    await key('ArrowDown', 'ArrowDown', 40)
    await tab()
    assert.match(await evaluate("document.activeElement.getAttribute('aria-label')"), /^Save disposition for /)
    await space()
    await until(() => evaluate("Array.from(document.querySelectorAll('dd')).some(dd => dd.textContent === 'Reviewed')"), 'Review action did not update the queue')
    console.log(`Accessible browser fixture passed at ${width}px: import, review, keyboard and truthful finding/report states`)

    await open('error', width, "Boolean(document.querySelector('input[type=file]')) && location.search === '?mode=error'")
    await chooseFile('fixture.txt')
    await submitImport()
    const fileError = await evaluate(`(() => {
      const input = document.querySelector('input[type=file]')
      const error = document.getElementById(input.getAttribute('aria-describedby'))
      return [input.getAttribute('aria-invalid'), error?.getAttribute('role'), error?.textContent]
    })()`)
    assert.deepEqual(fileError.slice(0, 2), ['true', 'alert'])
    assert.match(fileError[2], /Choose a nonempty JSON file/)
    await chooseFile('fixture.json')
    await submitImport()
    assert.equal(await evaluate("document.querySelector('input[type=file]').hasAttribute('aria-invalid')"), false)
    assert.equal(await evaluate("document.querySelector('[role=alert]').textContent"), 'The import could not be confirmed. No receipt is available.')
    assert.equal(await evaluate(`document.querySelector('[aria-label="Import receipt"]') === null`), true)
    assert.equal(await evaluate("document.querySelector('main [role=status]').textContent"), 'No evidence matches this filter.')
    await evaluate("document.querySelector('input[type=file]').focus()")
    await tab()
    await tab()
    assert.equal(await evaluate('document.activeElement.tagName'), 'SELECT')
    await assertReflow()
    console.log(`Browser failure fixture passed at ${width}px: error association, no receipt and keyboard exit`)
  }
}

const profile = await mkdtemp(join(tmpdir(), 'rescore-browser-'))
let vite
let chrome
let socket
try {
  process.chdir(new URL('..', import.meta.url).pathname)
  vite = await createServer({ server: { host: '127.0.0.1', port: 4176, strictPort: true } })
  await vite.listen()
  chrome = spawn(process.argv[2], [
    '--headless', '--no-sandbox', '--disable-gpu', '--disable-background-networking', '--no-first-run',
    '--remote-debugging-port=0', `--user-data-dir=${profile}`, 'about:blank',
  ], { stdio: ['ignore', 'ignore', 'ignore'] })
  chrome.once('error', error => console.error(error.message))
  const port = await until(async () => {
    try { return (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0] }
    catch (error) { if (error.code !== 'ENOENT') throw error; return null }
  }, 'Chrome did not start')
  const pages = await fetch(`http://127.0.0.1:${port}/json/list`, { signal: AbortSignal.timeout(5000) }).then(response => response.json())
  socket = new WebSocket(pages.find(page => page.type === 'page').webSocketDebuggerUrl)
  await once(socket, 'open', { signal: AbortSignal.timeout(5000) })
  await run(socket, 'http://127.0.0.1:4176/browser-fixtures/session-22.html')
} finally {
  socket?.close()
  if (chrome?.pid && chrome.exitCode === null && chrome.signalCode === null) {
    const closed = once(chrome, 'exit')
    chrome.kill('SIGKILL')
    await closed
  }
  await vite?.close()
  await rm(profile, { recursive: true, force: true, maxRetries: 15, retryDelay: 100 })
}
