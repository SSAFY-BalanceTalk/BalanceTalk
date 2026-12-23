<template>
<!-- 로비 첫 부분의 낙서: 말풍선 둘, 저울, 별, 구름 -->
<div class="doodles" aria-hidden="true">
  <svg class="doodle-ask" viewBox="0 0 130 100"><g filter="url(#crayon-0)"><path d="M14 16C40 4 92 6 112 20c12 14 8 40-10 46-20 6-40 5-52 3L26 88l4-24C6 56 2 30 14 16Z" fill="url(#hatch-red)"/></g><path d="M40 34c3-6 12-6 12 1 0 6-7 6-7 12M45 55v1M66 34c3-6 12-6 12 1 0 6-7 6-7 12M71 55v1" stroke="#fffbef" stroke-width="5" fill="none" stroke-linecap="round" filter="url(#pencil-1)"/></svg>
  <svg class="doodle-answer" viewBox="0 0 130 100"><g filter="url(#crayon-1)"><path d="M18 18C44 4 96 8 114 24c10 16 2 38-14 42l6 22-26-18C52 74 20 70 12 54 6 42 8 26 18 18Z" fill="url(#hatch-blue)"/></g><path d="M44 28v22M44 60v1M62 28v22M62 60v1M80 28v22M80 60v1" stroke="#ffcc00" stroke-width="6" fill="none" stroke-linecap="round" filter="url(#pencil-2)"/></svg>
  <svg class="doodle-cloud-left" viewBox="0 0 140 60"><path filter="url(#crayon-2)" d="M12 48C2 36 16 26 28 30 30 10 58 6 66 22c12-12 32-4 32 10 16-6 34 4 28 16Z" fill="url(#hatch-sky)"/></svg>
  <svg class="doodle-cloud-right" viewBox="0 0 140 60"><path filter="url(#crayon-0)" d="M12 48C2 36 16 26 28 30 30 10 58 6 66 22c12-12 32-4 32 10 16-6 34 4 28 16Z" fill="url(#hatch-sky)"/></svg>
  <svg class="doodle-star" viewBox="0 0 60 60"><path filter="url(#crayon-1)" d="M31 5l7 17 18 1-14 12 5 19-16-11-16 11 5-19L6 23l18-1Z" fill="url(#hatch-yellow)" stroke="#ffcc00" stroke-width="3" stroke-linejoin="round"/></svg>
  <svg class="doodle-scale" viewBox="0 0 120 100" fill="none" stroke="#2864a4" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><g filter="url(#pencil-0)"><path d="M60 12v70M38 86h44M18 32l84-12M18 32L6 58h25ZM102 20L90 46h25Z"/></g><path filter="url(#crayon-2)" d="M5 58h27c-2 14-25 14-27 0Z" fill="#ee4b2b"/><path filter="url(#crayon-2)" d="M89 46h27c-2 14-25 14-27 0Z" fill="#1f7d43"/></svg>
  <svg width="0" height="0" style="position:absolute"><defs>
    <pattern v-for="[n, a, b] in [['red', '#ee4b2b', '#f58467'], ['blue', '#2864a4', '#5b8fc6'], ['sky', '#7cc4ee', '#b5dcf0'], ['yellow', '#ffcc00', '#ffe27a']]" :id="'hatch-' + n" :key="n" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(32)"><rect width="7" height="7" :fill="b"/><rect width="4.6" height="7" :fill="a"/></pattern>
  </defs></svg>
</div>
</template>

<style scoped>
.doodles svg:not([width]) { position: absolute; overflow: visible; }
.doodle-ask { width: 104px; left: 9%; top: 44px; transform: rotate(-8deg); }
.doodle-answer { width: 104px; right: 9%; top: 36px; transform: rotate(7deg); }
.doodle-cloud-left { width: 112px; left: -26px; top: 168px; }
.doodle-cloud-right { width: 104px; right: -18px; top: 158px; }
.doodle-star { width: 40px; right: 24%; top: 22px; transform: rotate(12deg); }
.doodle-scale { width: 78px; left: 23%; top: 14px; transform: rotate(-4deg); }
@media (max-width: 900px) {
    .doodle-star, .doodle-scale { display: none; }
}
@media (max-width: 700px) {
    .doodle-ask { width: 54px; left: 8px; top: 8px; }
    .doodle-answer { width: 54px; right: 8px; top: 8px; }
    .doodle-cloud-left, .doodle-cloud-right { display: none; }
}
</style>
