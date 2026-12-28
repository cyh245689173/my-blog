<script setup lang="ts">
/**
 * 动态波浪分隔线：双层波浪以不同速度水平流动（path 双周期无缝循环）。
 * 默认用于 Hero 底部（白色波浪切在渐变上）；flip 用于页脚顶部（波浪向上拱）。
 */
withDefaults(defineProps<{ flip?: boolean }>(), { flip: false })
</script>

<template>
  <div class="wave-divider" :class="{ flip }" aria-hidden="true">
    <svg class="wave-svg wave-back" viewBox="0 0 2880 90" preserveAspectRatio="none">
      <path
        fill="currentColor"
        d="M0,48 C180,88 360,8 540,28 C720,48 900,88 1080,68 C1260,48 1380,28 1440,38 L1440,90 L0,90 Z"
      />
      <path
        fill="currentColor"
        d="M1440,48 C1620,88 1800,8 1980,28 C2160,48 2340,88 2520,68 C2700,48 2820,28 2880,38 L2880,90 L1440,90 Z"
      />
    </svg>
    <svg class="wave-svg wave-front" viewBox="0 0 2880 90" preserveAspectRatio="none">
      <path
        fill="currentColor"
        d="M0,58 C180,20 360,80 540,60 C720,40 900,20 1080,50 C1260,78 1380,40 1440,52 L1440,90 L0,90 Z"
      />
      <path
        fill="currentColor"
        d="M1440,58 C1620,20 1800,80 1980,60 C2160,40 2340,20 2520,50 C2700,78 2820,40 2880,52 L2880,90 L1440,90 Z"
      />
    </svg>
  </div>
</template>
