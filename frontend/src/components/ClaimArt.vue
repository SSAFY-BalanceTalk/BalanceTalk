<script setup>
import { computed, ref, watch } from 'vue'
import { buildClaimArt } from '../utils/claimArt.js'

const props = defineProps({
  text: { type: String, required: true },
  category: { type: String, default: '' },
  side: { type: String, default: '' }, // 'A' | 'B' | ''
  showMotif: { type: Boolean, default: true },
  imageUrl: { type: String, default: null }, // 카드 이미지가 있으면 그림 대신 보여 줍니다
})

// 이미지가 없거나 불러오지 못하면 주장 문구로 만든 그림을 보여 줍니다.
const imageFailed = ref(false)
watch(() => props.imageUrl, () => { imageFailed.value = false })
const showImage = computed(() => !!props.imageUrl && !imageFailed.value)

let uid = 0
const id = `ca-${Math.random().toString(36).slice(2, 8)}-${uid++}`

const art = computed(() => buildClaimArt(props.text, props.category, props.side))

const rays = computed(() =>
  Array.from({ length: 16 }, (_, i) => {
    const a1 = ((i * 22.5 + art.value.angle) * Math.PI) / 180
    const a2 = (((i + 0.5) * 22.5 + art.value.angle) * Math.PI) / 180
    const R = 320
    return `M150 150 L${150 + R * Math.cos(a1)} ${150 + R * Math.sin(a1)} L${150 + R * Math.cos(a2)} ${150 + R * Math.sin(a2)} Z`
  })
)

const waves = computed(() =>
  Array.from({ length: 9 }, (_, i) => {
    const y = 10 + i * 36
    const amp = 8 + (art.value.seed % 7)
    return `M-20 ${y} Q 25 ${y - amp} 70 ${y} T 160 ${y} T 250 ${y} T 340 ${y}`
  })
)

const starPath = (x, y, r) =>
  `M${x} ${y - r} Q${x} ${y} ${x + r} ${y} Q${x} ${y} ${x} ${y + r} Q${x} ${y} ${x - r} ${y} Q${x} ${y} ${x} ${y - r} Z`
</script>

<template>
<img v-if="showImage" :src="imageUrl" :alt="text" @error="imageFailed = true" class="block h-full w-full select-none object-cover" />
<svg v-else viewBox="0 0 300 300" preserveAspectRatio="xMidYMid slice" class="block h-full w-full select-none" role="img" :aria-label="text">
    <defs>
        <linearGradient :id="`${id}-bg`" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" :stop-color="art.palette.bg[0]" />
            <stop offset="1" :stop-color="art.palette.bg[1]" />
        </linearGradient>
        <radialGradient :id="`${id}-glow`" cx="0.5" cy="0.5" r="0.5">
            <stop offset="0" stop-color="#fff" stop-opacity="0.75" />
            <stop offset="1" stop-color="#fff" stop-opacity="0" />
        </radialGradient>
    </defs>

    <rect width="300" height="300" :fill="`url(#${id}-bg)`" />

    <!-- 배경 무늬 -->
    <g :fill="art.palette.accent" :stroke="art.palette.accent" opacity="0.16">
        <template v-if="art.pattern === 'rays'">
            <path v-for="(d, i) in rays" :key="i" :d="d" stroke="none" />
        </template>
        <template v-else-if="art.pattern === 'rings'">
            <circle v-for="i in 9" :key="i" cx="150" cy="150" :r="i * 22" fill="none" stroke-width="7" />
        </template>
        <template v-else-if="art.pattern === 'dots'">
            <template v-for="r in 11" :key="r">
                <circle v-for="c in 11" :key="c" :cx="(c - 1) * 30 + (r % 2) * 15" :cy="(r - 1) * 30" r="4.5" stroke="none" />
            </template>
        </template>
        <template v-else-if="art.pattern === 'stripes'">
            <g :transform="`rotate(${art.angle % 180} 150 150)`">
                <rect v-for="i in 14" :key="i" :x="-100 + i * 36" y="-100" width="16" height="500" stroke="none" />
            </g>
        </template>
        <template v-else-if="art.pattern === 'waves'">
            <path v-for="(d, i) in waves" :key="i" :d="d" fill="none" stroke-width="6" stroke-linecap="round" />
        </template>
        <template v-else>
            <g fill="none" stroke-width="2.5">
                <line v-for="i in 10" :key="'v' + i" :x1="i * 30" y1="0" :x2="i * 30" y2="300" />
                <line v-for="i in 10" :key="'h' + i" x1="0" :y1="i * 30" x2="300" :y2="i * 30" />
            </g>
        </template>
    </g>

    <!-- 반짝이 -->
    <path v-for="(s, i) in art.sparkles" :key="i" :d="starPath(s.x, s.y, s.r)" fill="#fff" opacity="0.8" />

    <!-- 메달리온 -->
    <circle cx="150" cy="150" r="118" :fill="`url(#${id}-glow)`" />
    <circle cx="150" cy="150" r="88" fill="#fff" fill-opacity="0.55" :stroke="art.palette.ink" stroke-width="3" />
    <circle cx="150" cy="150" r="78" fill="none" :stroke="art.palette.ink" stroke-opacity="0.35" stroke-width="1.5" stroke-dasharray="3 5" />

    <g v-if="showMotif" :transform="`rotate(${art.tilt} 150 150)`">
        <text x="150" y="156" text-anchor="middle" dominant-baseline="middle" font-size="92"
              font-family="'Segoe UI Emoji','Apple Color Emoji','Noto Color Emoji',sans-serif">{{ art.motif }}</text>
    </g>

    <!-- '안 하기' 계열 주장: 금지 표시 -->
    <g v-if="art.negated" opacity="0.92">
        <circle cx="150" cy="150" r="66" fill="none" stroke="#B4402F" stroke-width="11" />
        <line x1="104" y1="104" x2="196" y2="196" stroke="#B4402F" stroke-width="11" stroke-linecap="round" />
    </g>

    <!-- 안쪽 테두리 -->
    <rect x="10" y="10" width="280" height="280" rx="14" fill="none" stroke="#fff" stroke-opacity="0.55" stroke-width="2" />
</svg>
</template>
