
import {
  ref,
  reactive,
  computed,
  onBeforeUnmount
} from 'vue'

export function useAdminTable(fetcher, initialFilters = {}) {

  const rows = ref([])
  const total = ref(0)
  const loading = ref(false)
  const error = ref('')

  const page = ref(1)
  const size = ref(20)

  const filters = reactive({ ...initialFilters })

  let requestVersion = 0

  const totalPages = computed(() =>
    Math.max(1, Math.ceil(total.value / size.value))
  )

  async function load() {

    const version = ++requestVersion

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
          params[key] = value
        }
      })

      const result = await fetcher(params)

      if (version !== requestVersion) return

      rows.value = Array.isArray(result)
        ? result
        : result?.items ||
          result?.records ||
          result?.content ||
          []

      total.value = Number(
        result?.totalElements ??
        result?.total ??
        rows.value.length
      )

    } catch (exception) {

      if (version !== requestVersion) return

      rows.value = []
      total.value = 0

      error.value =
        exception.message || 'Unable to load records'

    } finally {

      if (version === requestVersion) {
        loading.value = false
      }
    }
  }

  function search() {
    page.value = 1
    return load()
  }

  function resetFilters() {
    Object.keys(filters).forEach(key => {
      filters[key] = initialFilters[key]
    })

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

  onBeforeUnmount(() => {
    requestVersion++
  })

  return {
    rows,
    total,
    loading,
    error,
    page,
    size,
    filters,
    totalPages,
    load,
    search,
    resetFilters,
    changePage,
    changeSize
  }
}
