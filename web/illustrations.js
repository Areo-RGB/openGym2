import { readFileSync, readdirSync } from 'node:fs'
import { unzipSync } from 'fflate'

const directory = new URL('./illustrations/', import.meta.url)

function* images() {
  const seen = new Set()
  for (const archive of readdirSync(directory).filter(name => name.endsWith('.zip')).sort()) {
    const files = unzipSync(readFileSync(new URL(archive, directory)))
    for (const [name, data] of Object.entries(files)) {
      if (!/^\d+\.webp$/.test(name) || seen.has(name)) {
        throw new Error(`Invalid or duplicate illustration: ${archive}/${name}`)
      }
      seen.add(name)
      yield [`exercise-media/still/${name}`, data]
    }
  }
  if (!seen.size) throw new Error('No exercise illustrations found')
}

export function illustrations() {
  return {
    name: 'exercise-illustrations',
    configureServer(server) {
      const files = new Map(images())
      server.middlewares.use((req, res, next) => {
        const data = files.get(req.url.split('?')[0].slice(1))
        if (!data) return next()
        res.setHeader('Content-Type', 'image/webp')
        res.end(data)
      })
    },
    generateBundle() {
      for (const [fileName, source] of images()) {
        this.emitFile({ type: 'asset', fileName, source })
      }
    },
  }
}
