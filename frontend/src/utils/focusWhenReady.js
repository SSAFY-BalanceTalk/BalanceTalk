import { watch } from 'vue'

// 입력창이 새로 나타나거나 다시 쓸 수 있게 되면 바로 타자를 칠 수 있도록 포커스를 옮깁니다.
export const focusWhenReady = (input, isDisabled) =>
  watch([input, isDisabled], ([el, disabled]) => { if (el && !disabled) el.focus() }, { immediate: true, flush: 'post' })
