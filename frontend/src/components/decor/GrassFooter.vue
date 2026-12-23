<script setup>
// 화면 아래 크레용 풀밭. 정해진 난수라 매번 같은 그림입니다.
let s = 7
const r = () => (s = (s * 16807) % 2147483647) / 2147483647
const W = 1600
const top = x => 78 - 46 * Math.abs(x / W * 2 - 1) ** 1.6 - 6 * Math.sin(x / 90)
const layers = ['#0f5c33', '#1f7d43', '#3a9a55'].map((c, k) => ({
  c, d: Array.from({ length: 210 }, () => {
    const x = r() * W, y = top(x) + k * 16 + r() * 26, l = 26 + r() * 30
    return `M${(x - l * .5).toFixed()} ${(y + l * 1.5).toFixed()}L${(x + l * .35).toFixed()} ${y.toFixed()}`
  }).join(''),
}))
const flowers = [[180, 34], [420, 62], [1130, 66], [1390, 36]]
</script>
<template>
<svg class="note-grass" :viewBox="`0 0 ${W} 150`" preserveAspectRatio="xMidYMax slice" aria-hidden="true">
  <g v-for="[x, y] in flowers" :key="x" filter="url(#crayon-0)">
    <path :d="`M${x} ${y}q-6 24-2 50`" stroke="#1f7d43" stroke-width="5" fill="none"/>
    <circle v-for="a in 6" :key="a" :cx="x + 11 * Math.cos(a * 1.047)" :cy="y + 11 * Math.sin(a * 1.047)" r="7.5" fill="#ffcc00"/>
    <circle :cx="x" :cy="y" r="5" fill="#d98a00"/>
  </g>
  <path :d="`M0 150V96Q${W / 4} 118 ${W / 2} 122T${W} 96V150Z`" fill="#1f7d43"/>
  <path v-for="l in layers" :key="l.c" :d="l.d" :stroke="l.c" stroke-width="7" stroke-linecap="round" fill="none" filter="url(#crayon-1)"/>
</svg>
</template>
