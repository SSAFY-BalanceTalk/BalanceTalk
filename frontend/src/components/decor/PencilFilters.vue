<template>
<!-- 연필 선의 떨림(3장)과 크레용 결. 버튼 위에서는 3장을 번갈아 보여 손그림 애니메이션처럼 움직입니다. -->
<svg width="0" height="0" style="position:absolute" aria-hidden="true">
  <filter v-for="(seed, i) in [3, 19, 42]" :id="'pencil-' + i" :key="seed" x="-5%" y="-10%" width="110%" height="120%" color-interpolation-filters="sRGB">
    <feTurbulence type="fractalNoise" baseFrequency="0.022" numOctaves="1" :seed="seed" result="w" />
    <feDisplacementMap in="SourceGraphic" in2="w" scale="5" xChannelSelector="R" yChannelSelector="G" result="d" />
    <feTurbulence type="fractalNoise" baseFrequency="0.75" numOctaves="1" :seed="seed" result="g" />
    <feColorMatrix in="g" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 -7 5.3" result="m" />
    <feComposite in="d" in2="m" operator="in" />
  </filter>
  <filter v-for="(seed, i) in [5, 23, 51]" :id="'crayon-' + i" :key="seed" x="-6%" y="-10%" width="112%" height="120%" color-interpolation-filters="sRGB">
    <feTurbulence type="fractalNoise" baseFrequency="0.07" numOctaves="1" :seed="seed" result="w" />
    <feDisplacementMap in="SourceGraphic" in2="w" scale="4" xChannelSelector="R" yChannelSelector="G" result="d" />
    <feTurbulence type="fractalNoise" baseFrequency="0.55" numOctaves="2" :seed="seed" result="g" />
    <feColorMatrix in="g" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 -6 4.75" result="m" />
    <feComposite in="d" in2="m" operator="in" />
  </filter>
  <filter v-for="(seed, i) in [8, 27, 63]" :id="'fill-' + i" :key="seed" x="-5%" y="-10%" width="110%" height="120%" color-interpolation-filters="sRGB">
    <feTurbulence type="fractalNoise" baseFrequency="0.05" numOctaves="2" :seed="seed" result="w" />
    <feDisplacementMap in="SourceGraphic" in2="w" scale="6" xChannelSelector="R" yChannelSelector="G" />
  </filter>
</svg>
</template>
