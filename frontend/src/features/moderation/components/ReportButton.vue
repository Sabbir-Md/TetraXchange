<template>

  <el-button
    v-if="authStore.isAuthenticated && targetId"
    text
    @click="visible = true"
  >
    <Flag :size="15" style="margin-right: 6px" />
    {{ isChinese ? '举报' : 'Report' }}
  </el-button>

  <el-dialog
    v-model="visible"
    :title="isChinese ? '提交举报' : 'Submit Report'"
    width="480px"
    class="tx-report-dialog"
    append-to-body
    align-center
    :lock-scroll="true"
    :close-on-click-modal="!busy"
    :close-on-press-escape="!busy"
    :show-close="!busy"
  >

    <el-form label-position="top">

      <el-form-item
        :label="isChinese ? '举报原因' : 'Report reason'"
        required
      >

        <el-select
          v-model="category"
          style="width: 100%"
          :disabled="busy"
        >
          <el-option
            v-for="item in categories"
            :key="item.value"
            :label="isChinese ? item.zh : item.en"
            :value="item.value"
          />
        </el-select>

      </el-form-item>

      <el-form-item
        :label="isChinese ? '详细说明' : 'Description'"
        required
      >

        <el-input
          v-model="description"
          type="textarea"
          :rows="4"
          maxlength="3000"
          show-word-limit
          :disabled="busy"
          :placeholder="
            isChinese
              ? '请描述您遇到的问题'
              : 'Please describe the issue'
          "
        />

      </el-form-item>

    </el-form>

    <template #footer>

      <el-button
        :disabled="busy"
        @click="visible = false"
      >
        {{ isChinese ? '取消' : 'Cancel' }}
      </el-button>

      <el-button
        type="primary"
        :loading="busy"
        :disabled="busy || !description.trim()"
        @click="submit"
      >
        {{ isChinese ? '提交举报' : 'Submit Report' }}
      </el-button>

    </template>

  </el-dialog>

</template>

<script setup>
import { ref, computed } from 'vue'
import { Flag } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'

import { moderationApi } from '../api/moderationApi'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { usePreferenceStore } from '@/stores/preferenceStore'

// ==========================================
// Component Properties
// ==========================================

const props = defineProps({

  targetType: {
    type: String,
    required: true
  },

  targetId: {
    type: [Number, String],
    required: true
  }

})

// ==========================================
// Stores
// ==========================================

const authStore = useAuthStore()
const preferenceStore = usePreferenceStore()

const isChinese = computed(
  () => preferenceStore.isChinese
)

// ==========================================
// Dialog State
// ==========================================

const visible = ref(false)
const busy = ref(false)
const category = ref('SCAM')
const description = ref('')

// ==========================================
// Report Categories
// ==========================================

const categories = [

  {
    value: 'SCAM',
    en: 'Scam or fraud',
    zh: '诈骗'
  },

  {
    value: 'PROHIBITED_ITEM',
    en: 'Prohibited item',
    zh: '违禁商品'
  },

  {
    value: 'MISLEADING_LISTING',
    en: 'Misleading listing',
    zh: '虚假商品信息'
  },

  {
    value: 'HARASSMENT',
    en: 'Harassment',
    zh: '骚扰'
  },

  {
    value: 'SPAM',
    en: 'Spam',
    zh: '垃圾信息'
  },

  {
    value: 'INAPPROPRIATE_CONTENT',
    en: 'Inappropriate content',
    zh: '不当内容'
  },

  {
    value: 'OTHER',
    en: 'Other',
    zh: '其他'
  }

]

// ==========================================
// Submit Report
// ==========================================

async function submit() {

  if (
    busy.value ||
    !authStore.isAuthenticated ||
    !props.targetId ||
    !description.value.trim()
  ) {
    return
  }

  const session = authStore.sessionVersion

  busy.value = true

  try {

    await moderationApi.report({

      targetType: props.targetType,

      targetId: props.targetId,

      category: category.value,

      description: description.value.trim()

    })

    if (session !== authStore.sessionVersion) {
      return
    }

    ElMessage.success(
      isChinese.value
        ? '举报已提交'
        : 'Report submitted successfully'
    )

    visible.value = false
    description.value = ''
    category.value = 'SCAM'

  } catch (error) {

    if (session === authStore.sessionVersion) {

      ElMessage.error(
        error.message ||
        (
          isChinese.value
            ? '无法提交举报'
            : 'Unable to submit report'
        )
      )

    }

  } finally {

    busy.value = false

  }

}

</script>

<style>

/* ==========================================
   Responsive Report Dialog
   Existing theme is preserved
========================================== */

.tx-report-dialog.el-dialog {

  width: 480px !important;

  max-width: calc(100vw - 32px);

  max-height: calc(100vh - 32px);
  max-height: calc(100dvh - 32px);

  margin: auto;

  box-sizing: border-box;

  display: flex;
  flex-direction: column;

}

/* ==========================================
   Dialog Header
========================================== */

.tx-report-dialog .el-dialog__header {

  flex-shrink: 0;

}

/* ==========================================
   Scrollable Dialog Content
========================================== */

.tx-report-dialog .el-dialog__body {

  min-height: 0;

  overflow-y: auto;
  overflow-x: hidden;

  overscroll-behavior: contain;

}

/* ==========================================
   Dialog Footer
========================================== */

.tx-report-dialog .el-dialog__footer {

  flex-shrink: 0;

  display: flex;
  align-items: center;
  justify-content: flex-end;

  flex-wrap: wrap;
  gap: 8px;

}

.tx-report-dialog .el-dialog__footer .el-button {

  margin: 0;

}

/* ==========================================
   Form Controls
========================================== */

.tx-report-dialog .el-form,
.tx-report-dialog .el-select,
.tx-report-dialog .el-textarea {

  width: 100%;

}

.tx-report-dialog .el-textarea__inner {

  resize: vertical;

}

/* ==========================================
   Mobile Responsive Layout
========================================== */

@media (max-width: 600px) {

  .tx-report-dialog.el-dialog {

    width: calc(100vw - 24px) !important;

    max-width: calc(100vw - 24px);

    max-height: calc(100vh - 24px);
    max-height: calc(100dvh - 24px);

  }

}

/* ==========================================
   Small Mobile Screens
========================================== */

@media (max-width: 360px) {

  .tx-report-dialog .el-dialog__footer {

    flex-wrap: wrap;

  }

  .tx-report-dialog .el-dialog__footer .el-button {

    flex: 1 1 100%;

  }

}

</style>