
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useI18n } from 'vue-i18n'

export function useManagementPage(api, initialFilters = {}) {

  const { t } = useI18n()

  const rows = ref([])
  const total = ref(0)
  const page = ref(1)
  const size = ref(20)

  const loading = ref(false)
  const error = ref('')

  const detailOpen = ref(false)
  const detailLoading = ref(false)
  const detailRecord = ref(null)

  const actionLoading = ref(false)

  const filters = reactive({
    ...initialFilters
  })

  let listVersion = 0
  let detailVersion = 0

  async function load() {

    const version = ++listVersion

    loading.value = true
    error.value = ''

    try {

      const params = {
        page: page.value,
        size: size.value
      }

      Object.entries(filters).forEach(([key, value]) => {

        if (
          value !== '' &&
          value !== null &&
          value !== undefined
        ) {
          params[key] = typeof value === 'string'
            ? value.trim()
            : value
        }
      })

      const result = await api.list(params)

      if (version !== listVersion) return

        rows.value = Array.isArray(result?.items)
        ? result.items
        : Array.isArray(result?.content)
            ? result.content
            : Array.isArray(result)
            ? result
            : []

     total.value = Number(
  result?.totalElements ?? rows.value.length
)

    } catch (err) {

      if (version !== listVersion) return

      rows.value = []
      total.value = 0

      error.value = err.message || t('admin.requestFailed')

    } finally {

      if (version === listVersion) {
        loading.value = false
      }
    }
  }

  function search() {
    page.value = 1
    return load()
  }

  function reset() {
    Object.assign(filters, initialFilters)
    return search()
  }

  function changePage(value) {
    page.value = value
    return load()
  }

  function changeSize(value) {
    size.value = value
    page.value = 1
    return load()
  }

  async function openDetail(id) {

    const version = ++detailVersion

    detailOpen.value = true
    detailLoading.value = true
    detailRecord.value = null

    try {

      const result = await api.detail(id)

      if (version === detailVersion) {
        detailRecord.value = result
      }

    } catch (err) {

      if (version === detailVersion) {
        ElMessage.error(err.message || t('admin.requestFailed'))
      }

    } finally {

      if (version === detailVersion) {
        detailLoading.value = false
      }
    }
  }

  async function executeAction(id, action, label) {

    if (actionLoading.value) return

    actionLoading.value = true

    try {

      const { value } = await ElMessageBox.prompt(
        t('admin.reasonDescription'),
        label,
        {
          confirmButtonText: t('admin.confirm'),
          cancelButtonText: t('admin.cancel'),
          inputType: 'textarea',
          inputPlaceholder: t('admin.reason'),
          inputValidator: value => {

            const reason = String(value || '').trim()

            if (!reason || reason.length > 400) {
              return t('admin.invalidReason')
            }

            return true
          },
          closeOnClickModal: false
        }
      )

      await action(id, value.trim())

      ElMessage.success(t('admin.operationSuccess'))

      await load()

      if (
        detailOpen.value &&
        detailRecord.value?.id === id
      ) {
        await openDetail(id)
      }

    } catch (err) {

      if (err !== 'cancel' && err !== 'close') {
        ElMessage.error(
          err?.message || t('admin.requestFailed')
        )
      }

    } finally {

      actionLoading.value = false
    }
  }

  onMounted(load)

  onBeforeUnmount(() => {
    listVersion++
    detailVersion++
  })

  return {
    rows,
    total,
    page,
    size,
    loading,
    error,
    filters,

    detailOpen,
    detailLoading,
    detailRecord,
    actionLoading,

    load,
    search,
    reset,
    changePage,
    changeSize,
    openDetail,
    executeAction
  }
}
