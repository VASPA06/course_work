<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import deerIcon from '@/assets/deer.png'
import wolfIcon from '@/assets/wolf.png'
import grassIcon from '@/assets/grass.png'

// Обновленный интерфейс под легкий DTO с бэкенда
interface EntityCoordinate {
  x: number
  y: number
  entityCode: number // Код приходит напрямую (1, 2 или 3)
  entityTypeName?: string
}

const props = defineProps<{
  cols: number
  rows: number
  cellSize: number
  entities: EntityCoordinate[]
}>()

const canvasRef = ref<HTMLCanvasElement | null>(null)
const scrollContainerRef = ref<HTMLDivElement | null>(null)

const totalWidth = props.cols * props.cellSize
const totalHeight = props.rows * props.cellSize

const scrollX = ref(0)
const scrollY = ref(0)

// Кэш изображений
const images = {
  deer: new Image(),
  wolf: new Image(),
  grass: new Image()
}
images.deer.src = deerIcon
images.wolf.src = wolfIcon
images.grass.src = grassIcon

function drawGrid() {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  ctx.clearRect(0, 0, canvas.width, canvas.height)

  ctx.save()
  ctx.translate(-scrollX.value, -scrollY.value)

  // Отрисовка линий сетки
  ctx.beginPath()
  ctx.strokeStyle = '#eeeeee'
  ctx.lineWidth = 1

  for (let i = 0; i <= props.cols; i++) {
    const x = i * props.cellSize
    ctx.moveTo(x, 0)
    ctx.lineTo(x, totalHeight)
  }
  for (let j = 0; j <= props.rows; j++) {
    const y = j * props.cellSize
    ctx.moveTo(0, y)
    ctx.lineTo(totalWidth, y)
  }
  ctx.stroke()

  // Отрисовка сущностей (Хищники, Жертвы, Еда)
  props.entities.forEach(entity => {
    const x = entity.x * props.cellSize
    const y = entity.y * props.cellSize
    let img = images.grass // По умолчанию Еда (код 3)

    // Приводим к числу для надежности (защита от строк "1" и "2")
    const code = Number(entity.entityCode)

    if (code === 1) {
      img = images.wolf // Код 1 - Хищник (волк)
    } else if (code === 2) {
      img = images.deer // Код 2 - Жертва (олень)
    }

    ctx.drawImage(img, x, y, props.cellSize, props.cellSize)
  })

  ctx.strokeStyle = '#333'
  ctx.strokeRect(0, 0, totalWidth, totalHeight)

  ctx.restore()
}

function handleScroll(e: Event) {
  const target = e.target as HTMLDivElement
  scrollX.value = target.scrollLeft
  scrollY.value = target.scrollTop
  drawGrid()
}

function resizeCanvas() {
  const canvas = canvasRef.value
  const container = scrollContainerRef.value
  if (!canvas || !container) return

  canvas.width = container.clientWidth
  canvas.height = container.clientHeight
  drawGrid()
}

// Следим за обновлением массива сущностей на каждом шаге
watch(() => props.entities, drawGrid, { deep: true })

onMounted(() => {
  resizeCanvas()
  window.addEventListener('resize', resizeCanvas)

  // Перерисовываем сетку при загрузке картинок
  Object.values(images).forEach(img => {
    img.onload = drawGrid
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeCanvas)
})
</script>

<template>
  <div
    ref="scrollContainerRef"
    class="scroll-viewer"
    @scroll="handleScroll"
  >
    <div
      class="grid-spacer"
      :style="{ width: totalWidth + 'px', height: totalHeight + 'px' }"
    >
      <canvas
        ref="canvasRef"
        class="sticky-canvas"
      />
    </div>
  </div>
</template>

<style scoped>
.scroll-viewer {
  width: 100%;
  height: calc(100vh - 160px);
  overflow: auto;
  background-color: #f5f5f5;
  position: relative;
  border: 1px solid #ddd;
}

.sticky-canvas {
  position: sticky;
  top: 0;
  left: 0;
  background-color: white;
  display: block;
  pointer-events: none;
}

.grid-spacer {
  margin: 0;
  padding: 0;
  pointer-events: none;
}

.scroll-viewer::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}
.scroll-viewer::-webkit-scrollbar-track {
  background: #f1f1f1;
}
.scroll-viewer::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 5px;
}
.scroll-viewer::-webkit-scrollbar-thumb:hover {
  background: #aaa;
}
</style>
