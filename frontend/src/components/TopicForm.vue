<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import { shrinkImage } from '../api/image.js'
import { useLobbyStore } from '../stores/lobby.js'

// 주제 추가(관리자), 제안(사용자), 제안 검토(관리자)에 함께 쓰는 입력 폼. submit으로 입력값을 넘깁니다.
const props = defineProps({
  topic: { type: Object, default: null }, // 검토할 제안. 없으면 빈 폼입니다.
  submitLabel: { type: String, required: true },
  busy: { type: Boolean, default: false },
})
const emit = defineEmits(['submit'])

const { categories } = storeToRefs(useLobbyStore())
const options = computed(() => categories.value.filter((c) => c.apiId))

const form = reactive({
  categoryId: props.topic?.categoryId ?? null,
  question: props.topic?.question ?? '',
  assumptions: props.topic?.assumptions ?? '',
})
const newSide = (side) => ({
  side,
  label: props.topic?.[`side${side}`] ?? '',
  file: null, // 새로 고른 이미지
  imageUrl: props.topic?.[`side${side}ImageUrl`] ?? null, // 미리보기 주소
  error: '',
})
const sides = reactive([newSide('A'), newSide('B')])
const categoryKey = computed(() => options.value.find((c) => c.apiId === form.categoryId)?.id)

const releasePreview = (side) => { if (side.file) URL.revokeObjectURL(side.imageUrl) }
onBeforeUnmount(() => sides.forEach(releasePreview))

const loadingImages = ref(0)
const pickImage = async (side, event) => {
  const file = event.target.files[0]
  event.target.value = '' // 같은 파일을 다시 골라도 change가 일어나게 합니다
  if (!file) return
  side.error = ''
  loadingImages.value++
  try {
    const small = await shrinkImage(file)
    releasePreview(side)
    side.file = small
    side.imageUrl = URL.createObjectURL(small)
  } catch {
    side.error = '열 수 없는 이미지예요. JPG나 PNG로 올려 주세요.'
  } finally {
    loadingImages.value--
  }
}
const removeImage = (side) => {
  releasePreview(side)
  side.file = null
  side.imageUrl = null
}

const isIncomplete = computed(() =>
  !form.categoryId || !form.question.trim() || sides.some((side) => !side.label.trim()))

const submit = () => {
  if (isIncomplete.value || props.busy || loadingImages.value) return
  const values = { ...form }
  for (const side of sides) {
    values[`side${side.side}Label`] = side.label
    values[`side${side.side}Image`] = side.file
    // 제안에 있던 이미지를 관리자가 뺀 경우
    values[`removeSide${side.side}Image`] = !!props.topic?.[`side${side.side}ImageUrl`] && !side.imageUrl
  }
  emit('submit', values)
}
</script>

<template>
<form @submit.prevent="submit" class="space-y-5">
    <fieldset>
        <legend class="field-label">카테고리</legend>
        <div class="flex flex-wrap gap-1.5">
            <button
                v-for="cat in options"
                :key="cat.id"
                type="button"
                :aria-pressed="form.categoryId === cat.apiId"
                @click="form.categoryId = cat.apiId"
                :class="form.categoryId === cat.apiId
                    ? 'border-olive-600 bg-olive-50 text-olive-800'
                    : 'border-beige-300 bg-white/60 text-beige-700 hover:border-beige-400'"
                class="h-8 rounded-full border px-3 text-xs font-bold transition">
                {{ cat.label }}
            </button>
        </div>
    </fieldset>

    <label class="block">
        <span class="field-label">질문</span>
        <input v-model="form.question" type="text" maxlength="100" placeholder="예) 탕수육, 어떻게 먹을까?" class="field">
    </label>

    <label class="block">
        <span class="field-label">전제 <span class="font-normal text-beige-500">(선택)</span></span>
        <input v-model="form.assumptions" type="text" maxlength="500" placeholder="예) 둘 다 갓 튀긴 탕수육이다" class="field">
    </label>

    <div class="grid grid-cols-2 gap-3 sm:gap-5">
        <div v-for="side in sides" :key="side.side" class="space-y-2">
            <label class="block">
                <span class="field-label">{{ side.side }} 입장</span>
                <input v-model="side.label" type="text" maxlength="50" :placeholder="side.side === 'A' ? '예) 부먹' : '예) 찍먹'" class="field">
            </label>
            <div class="aspect-square overflow-hidden rounded-2xl border border-beige-300">
                <ClaimArt :text="side.label" :category="categoryKey" :image-url="side.imageUrl" />
            </div>
            <div class="flex flex-wrap gap-1.5">
                <label class="btn btn-sm btn-outline cursor-pointer focus-within:ring-2 focus-within:ring-olive-600/60">
                    {{ side.imageUrl ? '이미지 바꾸기' : '이미지 올리기' }}
                    <input type="file" accept="image/jpeg,image/png,image/webp" :aria-label="`${side.side} 입장 이미지`" class="sr-only" @change="pickImage(side, $event)">
                </label>
                <button v-if="side.imageUrl" type="button" @click="removeImage(side)" class="btn btn-sm btn-ghost">빼기</button>
            </div>
            <p v-if="side.error" class="text-xs font-semibold text-red-600">{{ side.error }}</p>
        </div>
    </div>
    <p class="text-xs text-beige-600">이미지를 올리지 않으면 지금 보이는 자동 그림이 카드에 들어가요.</p>

    <button type="submit" :disabled="isIncomplete || busy || loadingImages > 0" class="btn btn-lg btn-primary w-full rounded-xl">
        {{ busy ? '저장 중...' : submitLabel }}
    </button>
</form>
</template>
