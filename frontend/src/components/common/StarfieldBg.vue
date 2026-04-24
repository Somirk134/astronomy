<template>
  <canvas ref="canvasRef" class="starfield-canvas" aria-hidden="true" />
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let animId = null
let resizeObserver = null

const STAR_COUNT = 260
const NEBULA_COUNT = 4

function initCanvas(canvas) {
  const ctx = canvas.getContext('2d')
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  let width = 0
  let height = 0
  let stars = []
  let nebulas = []
  let cityLights = []
  let satellites = []
  let time = 0

  function resize() {
    width = canvas.offsetWidth
    height = canvas.offsetHeight
    canvas.width = Math.max(1, Math.floor(width * dpr))
    canvas.height = Math.max(1, Math.floor(height * dpr))
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
    stars = Array.from({ length: STAR_COUNT }, () => createStar(width, height))
    nebulas = Array.from({ length: NEBULA_COUNT }, (_, index) => createNebula(width, height, index))
    cityLights = createCityLights(width, height)
    satellites = createSatellites()
  }

  function createStar(w, h) {
    const sizeSeed = Math.random()
    return {
      x: Math.random() * w,
      y: Math.random() * h,
      radius: sizeSeed < 0.72 ? 0.55 : sizeSeed < 0.94 ? 1.05 : 1.8,
      opacity: 0.15 + Math.random() * 0.76,
      phase: Math.random() * Math.PI * 2,
      speed: 0.35 + Math.random() * 1.2,
      drift: 0.02 + Math.random() * 0.08
    }
  }

  function createNebula(w, h, index) {
    const colors = [
      [64, 142, 255],
      [121, 91, 255],
      [35, 205, 235],
      [245, 197, 66]
    ]
    const anchors = [
      [0.18, 0.28],
      [0.78, 0.18],
      [0.34, 0.72],
      [0.88, 0.62]
    ]
    return {
      x: anchors[index][0] * w,
      y: anchors[index][1] * h,
      radius: Math.max(w, h) * (0.18 + Math.random() * 0.08),
      color: colors[index],
      opacity: 0.035 + Math.random() * 0.03,
      phase: Math.random() * Math.PI * 2
    }
  }

  function drawNebula(n) {
    const pulse = 0.8 + Math.sin(time * 0.22 + n.phase) * 0.2
    const grad = ctx.createRadialGradient(n.x, n.y, 0, n.x, n.y, n.radius)
    grad.addColorStop(0, `rgba(${n.color.join(',')},${n.opacity * pulse})`)
    grad.addColorStop(0.55, `rgba(${n.color.join(',')},${n.opacity * 0.32})`)
    grad.addColorStop(1, `rgba(${n.color.join(',')},0)`)
    ctx.fillStyle = grad
    ctx.beginPath()
    ctx.arc(n.x, n.y, n.radius, 0, Math.PI * 2)
    ctx.fill()
  }

  function drawStars() {
    for (const star of stars) {
      const flicker = star.opacity * (0.68 + Math.sin(time * star.speed + star.phase) * 0.32)
      star.x += reduceMotion ? 0 : star.drift
      if (star.x > width + 4) star.x = -4

      if (star.radius > 1.4) {
        const glow = ctx.createRadialGradient(star.x, star.y, 0, star.x, star.y, star.radius * 6)
        glow.addColorStop(0, `rgba(210,230,255,${flicker * 0.42})`)
        glow.addColorStop(1, 'rgba(210,230,255,0)')
        ctx.fillStyle = glow
        ctx.beginPath()
        ctx.arc(star.x, star.y, star.radius * 6, 0, Math.PI * 2)
        ctx.fill()
      }

      ctx.fillStyle = `rgba(232,242,255,${flicker})`
      ctx.beginPath()
      ctx.arc(star.x, star.y, star.radius, 0, Math.PI * 2)
      ctx.fill()
    }
  }

  function drawMeteor() {
    const cycle = (time * 0.09) % 1
    if (cycle > 0.32 || reduceMotion) return
    const progress = cycle / 0.32
    const startX = width * 0.82 - progress * width * 0.42
    const startY = height * 0.12 + progress * height * 0.26
    const endX = startX - 130
    const endY = startY + 70
    const grad = ctx.createLinearGradient(startX, startY, endX, endY)
    grad.addColorStop(0, 'rgba(255,255,255,0.95)')
    grad.addColorStop(0.35, 'rgba(128,195,255,0.42)')
    grad.addColorStop(1, 'rgba(128,195,255,0)')
    ctx.strokeStyle = grad
    ctx.lineWidth = 1.4
    ctx.beginPath()
    ctx.moveTo(startX, startY)
    ctx.lineTo(endX, endY)
    ctx.stroke()
  }

  function getEarthGeometry(w = width, h = height) {
    return {
      cx: w * 0.5,
      cy: h + Math.min(w, h) * 0.32,
      radius: Math.max(w, h) * 0.62
    }
  }

  function earthSurfaceY(earth, x) {
    const dx = x - earth.cx
    const inside = Math.max(0, earth.radius * earth.radius - dx * dx)
    return earth.cy - Math.sqrt(inside)
  }

  function isInsideEarth(earth, x, y) {
    const dx = x - earth.cx
    const dy = y - earth.cy
    return dx * dx + dy * dy <= earth.radius * earth.radius
  }

  function makeEarthPath(earth) {
    ctx.beginPath()
    ctx.arc(earth.cx, earth.cy, earth.radius, Math.PI, Math.PI * 2)
    ctx.lineTo(width, height)
    ctx.lineTo(0, height)
    ctx.closePath()
  }

  function seeded(seed) {
    const n = Math.sin(seed * 12.9898) * 43758.5453123
    return n - Math.floor(n)
  }

  function clamp(value, min, max) {
    return Math.max(min, Math.min(max, value))
  }

  function createCityLights(w, h) {
    const earth = getEarthGeometry(w, h)
    const anchors = [
      [0.11, 0.23, 0.085, 0.75, 10],
      [0.18, 0.36, 0.095, 0.55, 8],
      [0.27, 0.18, 0.075, 0.68, 9],
      [0.35, 0.43, 0.11, 0.5, 7],
      [0.45, 0.24, 0.075, 0.38, 6],
      [0.58, 0.31, 0.09, 0.46, 7],
      [0.67, 0.19, 0.07, 0.72, 10],
      [0.74, 0.39, 0.105, 0.58, 8],
      [0.83, 0.25, 0.08, 0.62, 9],
      [0.91, 0.34, 0.075, 0.42, 6]
    ]

    return anchors.flatMap(([xRatio, depth, spread, intensity, count], anchorIndex) => {
      return Array.from({ length: count }, (_, pointIndex) => {
        const seed = (anchorIndex + 1) * 100 + pointIndex
        const x = xRatio * w + (seeded(seed) - 0.5) * spread * w
        const surfaceY = earthSurfaceY(earth, x)
        const visibleDepth = Math.max(120, h - surfaceY)
        const localDepth = clamp(depth + (seeded(seed + 17) - 0.5) * 0.12, 0.08, 0.72)
        const y = surfaceY + visibleDepth * localDepth + (seeded(seed + 29) - 0.5) * h * 0.025
        if (!isInsideEarth(earth, x, y)) return null

        const centerFade = 1 - Math.max(0, 1 - Math.abs(x / w - 0.5) / 0.24) * 0.35
        return {
          x,
          y,
          radius: 0.55 + seeded(seed + 41) * 1.25,
          halo: 7 + seeded(seed + 53) * 18,
          opacity: (0.045 + seeded(seed + 61) * 0.11) * intensity * centerFade,
          phase: seeded(seed + 73) * Math.PI * 2
        }
      }).filter(Boolean)
    })
  }

  function drawEarthTexture(earth) {
    const patches = [
      [0.18, 0.25, 0.11, 0.035, -0.18],
      [0.31, 0.49, 0.14, 0.045, 0.08],
      [0.47, 0.33, 0.1, 0.03, 0.22],
      [0.63, 0.43, 0.13, 0.04, -0.12],
      [0.79, 0.28, 0.12, 0.032, 0.16]
    ]

    ctx.save()
    ctx.fillStyle = 'rgba(43, 83, 89, .11)'
    for (const [xRatio, depth, rxRatio, ryRatio, rotation] of patches) {
      const x = width * xRatio
      const surfaceY = earthSurfaceY(earth, x)
      const y = surfaceY + (height - surfaceY) * depth
      ctx.beginPath()
      ctx.ellipse(x, y, width * rxRatio, height * ryRatio, rotation, 0, Math.PI * 2)
      ctx.fill()
    }

    ctx.strokeStyle = 'rgba(168, 210, 230, .045)'
    ctx.lineWidth = 1
    for (let i = 0; i < 8; i += 1) {
      const y = height * (0.2 + i * 0.085)
      ctx.beginPath()
      ctx.moveTo(width * 0.06, y)
      ctx.bezierCurveTo(width * 0.28, y - 28, width * 0.48, y + 36, width * 0.7, y + 6)
      ctx.bezierCurveTo(width * 0.82, y - 12, width * 0.91, y + 12, width * 0.98, y - 4)
      ctx.stroke()
    }
    ctx.restore()
  }

  function drawCityLights() {
    for (const light of cityLights) {
      const pulse = 0.82 + Math.sin(time * 0.8 + light.phase) * 0.18
      const halo = ctx.createRadialGradient(light.x, light.y, 0, light.x, light.y, light.halo)
      halo.addColorStop(0, `rgba(255, 213, 128, ${light.opacity * pulse})`)
      halo.addColorStop(0.22, `rgba(255, 178, 74, ${light.opacity * 0.42 * pulse})`)
      halo.addColorStop(1, 'rgba(255, 178, 74, 0)')
      ctx.fillStyle = halo
      ctx.beginPath()
      ctx.arc(light.x, light.y, light.halo, 0, Math.PI * 2)
      ctx.fill()

      ctx.fillStyle = `rgba(255, 226, 154, ${Math.min(0.42, light.opacity * 2.4 * pulse)})`
      ctx.beginPath()
      ctx.arc(light.x, light.y, light.radius, 0, Math.PI * 2)
      ctx.fill()
    }
  }

  function drawEarthLimb() {
    const earth = getEarthGeometry()
    const surface = ctx.createLinearGradient(0, earthSurfaceY(earth, earth.cx), 0, height)
    surface.addColorStop(0, 'rgba(14, 37, 68, .82)')
    surface.addColorStop(0.2, 'rgba(7, 18, 38, .94)')
    surface.addColorStop(0.62, 'rgba(2, 7, 18, .98)')
    surface.addColorStop(1, 'rgba(1, 4, 11, 1)')

    ctx.save()
    makeEarthPath(earth)
    ctx.fillStyle = surface
    ctx.fill()
    ctx.clip()
    drawEarthTexture(earth)
    drawCityLights()
    ctx.restore()

    const atmosphere = ctx.createRadialGradient(earth.cx, earth.cy, earth.radius * 0.76, earth.cx, earth.cy, earth.radius)
    atmosphere.addColorStop(0, 'rgba(8,15,34,0)')
    atmosphere.addColorStop(0.8, 'rgba(15,86,150,0)')
    atmosphere.addColorStop(0.9, 'rgba(58,166,255,0.18)')
    atmosphere.addColorStop(0.96, 'rgba(162,215,255,0.28)')
    atmosphere.addColorStop(1, 'rgba(35,115,205,0.16)')

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    makeEarthPath(earth)
    ctx.fillStyle = atmosphere
    ctx.fill()
    ctx.restore()

    ctx.save()
    ctx.shadowColor = 'rgba(83, 172, 255, .34)'
    ctx.shadowBlur = 14
    ctx.strokeStyle = 'rgba(154, 215, 255, .3)'
    ctx.lineWidth = 2
    ctx.beginPath()
    ctx.arc(earth.cx, earth.cy, earth.radius, Math.PI * 1.03, Math.PI * 1.97)
    ctx.stroke()
    ctx.restore()
  }

  function drawOrbitPaths() {
    drawOrbitPath(0.45, 0.24, -0.18, 'rgba(142,196,255,0.105)', [8, 10])
    drawOrbitPath(0.63, 0.32, 0.12, 'rgba(142,196,255,0.06)', [14, 18])
    drawOrbitPath(0.33, 0.14, -0.34, 'rgba(246, 200, 61, 0.045)', [5, 14])
  }

  function drawOrbitPath(rxRatio, ryRatio, rotation, color, dash) {
    ctx.save()
    ctx.translate(width * 0.5, height * 0.42)
    ctx.rotate(rotation)
    ctx.strokeStyle = color
    ctx.lineWidth = 1
    ctx.setLineDash(dash)
    ctx.beginPath()
    ctx.ellipse(0, 0, width * rxRatio, height * ryRatio, 0, 0, Math.PI * 2)
    ctx.stroke()
    ctx.restore()
    ctx.setLineDash([])
  }

  function createSatellites() {
    return [
      { rx: 0.42, ry: 0.19, rotation: -0.2, speed: 0.018, phase: 0.08, scale: 0.86, alpha: 0.78 },
      { rx: 0.62, ry: 0.29, rotation: 0.12, speed: 0.012, phase: 0.58, scale: 0.38, alpha: 0.38 },
      { rx: 0.54, ry: 0.16, rotation: -0.34, speed: 0.021, phase: 0.33, scale: 0.28, alpha: 0.3 }
    ]
  }

  function drawSatellites() {
    const earth = getEarthGeometry()
    for (const satellite of satellites) {
      const progress = reduceMotion ? satellite.phase : (satellite.phase + time * satellite.speed) % 1
      const angle = progress * Math.PI * 2
      const cosR = Math.cos(satellite.rotation)
      const sinR = Math.sin(satellite.rotation)
      const localX = Math.cos(angle) * width * satellite.rx
      const localY = Math.sin(angle) * height * satellite.ry
      const x = width * 0.5 + localX * cosR - localY * sinR
      const y = height * 0.42 + localX * sinR + localY * cosR
      const depth = 0.58 + Math.sin(angle + 0.9) * 0.42
      const baseScale = Math.max(0.72, Math.min(1.16, width / 1440))
      const scale = satellite.scale * baseScale * (0.72 + depth * 0.42)
      let alpha = satellite.alpha * (0.48 + depth * 0.52)

      if (y > earthSurfaceY(earth, x) + 18) alpha *= 0.42
      if (alpha < 0.035) continue

      drawSatelliteShape(x, y, angle + satellite.rotation + Math.PI / 2, scale, alpha)
    }
  }

  function drawSatelliteShape(x, y, rotation, scale, alpha) {
    ctx.save()
    ctx.translate(x, y)
    ctx.rotate(rotation)
    ctx.scale(scale, scale)
    ctx.globalAlpha = alpha

    if (scale < 0.38) {
      ctx.shadowColor = 'rgba(188, 226, 255, .9)'
      ctx.shadowBlur = 12
      ctx.fillStyle = 'rgba(232, 244, 255, .92)'
      ctx.beginPath()
      ctx.arc(0, 0, 2.6, 0, Math.PI * 2)
      ctx.fill()
      ctx.strokeStyle = 'rgba(150, 204, 255, .58)'
      ctx.lineWidth = 1.2
      ctx.beginPath()
      ctx.moveTo(-22, 0)
      ctx.lineTo(14, 0)
      ctx.stroke()
      ctx.restore()
      return
    }

    ctx.shadowColor = 'rgba(142, 207, 255, .34)'
    ctx.shadowBlur = 16
    ctx.strokeStyle = 'rgba(226, 240, 255, .78)'
    ctx.lineWidth = 1.15
    ctx.fillStyle = 'rgba(218, 232, 248, .46)'

    ctx.fillRect(-10, -6, 20, 12)
    ctx.strokeRect(-10, -6, 20, 12)
    ctx.fillRect(-4, -14, 8, 28)
    ctx.strokeRect(-4, -14, 8, 28)

    ctx.strokeStyle = 'rgba(132, 191, 255, 0.78)'
    ctx.fillStyle = 'rgba(64, 126, 214, 0.34)'
    ctx.fillRect(-72, -15, 48, 30)
    ctx.strokeRect(-72, -15, 48, 30)
    ctx.fillRect(24, -15, 48, 30)
    ctx.strokeRect(24, -15, 48, 30)

    ctx.strokeStyle = 'rgba(226, 241, 255, 0.58)'
    ctx.beginPath()
    ctx.moveTo(-24, 0)
    ctx.lineTo(24, 0)
    ctx.moveTo(-72, 0)
    ctx.lineTo(-10, 0)
    ctx.moveTo(10, 0)
    ctx.lineTo(72, 0)
    ctx.stroke()

    ctx.shadowColor = 'rgba(255, 232, 174, .95)'
    ctx.shadowBlur = 11
    ctx.fillStyle = 'rgba(255, 228, 164, .92)'
    ctx.beginPath()
    ctx.arc(12, -7, 1.5, 0, Math.PI * 2)
    ctx.fill()
    ctx.restore()
  }

  function draw() {
    ctx.clearRect(0, 0, width, height)
    time += reduceMotion ? 0.004 : 0.016
    nebulas.forEach(drawNebula)
    drawStars()
    drawMeteor()
    drawEarthLimb()
    drawOrbitPaths()
    drawSatellites()
    animId = requestAnimationFrame(draw)
  }

  resize()
  resizeObserver = new ResizeObserver(resize)
  resizeObserver.observe(canvas)
  draw()
}

onMounted(() => {
  if (canvasRef.value) initCanvas(canvasRef.value)
})

onUnmounted(() => {
  if (animId) cancelAnimationFrame(animId)
  if (resizeObserver) resizeObserver.disconnect()
})
</script>

<style scoped>
.starfield-canvas {
  position: fixed;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}
</style>
