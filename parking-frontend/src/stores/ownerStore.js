import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ownerApi } from '@/api/ownerApi'

export const useOwnerStore = defineStore('owners', () => {
  const owners = ref([])
  const loading = ref(false)
  const error = ref(null)

  const page = ref(0)
  const size = ref(10)
  const totalElements = ref(0)

  const totalPages = computed(() => {
    if (totalElements.value === 0) return 0
    return Math.ceil(totalElements.value / size.value)
  })

  const fetchOwners = async (newPage = page.value) => {
    loading.value = true
    error.value = null
    try {
      const response = await ownerApi.getAll(newPage, size.value)

      if (response.data?.content) {
        owners.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        page.value = newPage
      } else if (Array.isArray(response.data)) {
        owners.value = response.data
        totalElements.value = response.data.length
        page.value = 0
      } else if (response.data?.owners) {
        owners.value = response.data.owners || []
        totalElements.value = owners.value.length
        page.value = 0
      } else {
        owners.value = []
        totalElements.value = 0
      }
    } catch (err) {
      error.value = 'Ошибка загрузки владельцев'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const searchOwners = async (name) => {
    if (!name) {
      await fetchOwners()
      return
    }
    loading.value = true
    error.value = null
    try {
      const response = await ownerApi.search(name)
      if (response.data) {
        owners.value = [response.data]
        totalElements.value = 1
        page.value = 0
      } else {
        owners.value = []
        totalElements.value = 0
      }
    } catch (err) {
      if (err.response?.status === 404) {
        owners.value = []
        totalElements.value = 0
      } else {
        error.value = 'Ошибка поиска'
      }
    } finally {
      loading.value = false
    }
  }

  const createOwner = async (ownerData) => {
    loading.value = true
    error.value = null
    try {
      const response = await ownerApi.create(ownerData)
      await fetchOwners()
      return response.data
    } catch (err) {
      error.value = 'Ошибка создания владельца'
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateOwner = async (id, ownerData) => {
    loading.value = true
    error.value = null
    try {
      const response = await ownerApi.update(id, ownerData)
      await fetchOwners()
      return response.data
    } catch (err) {
      error.value = 'Ошибка обновления владельца'
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteOwner = async (id) => {
    loading.value = true
    error.value = null
    try {
      await ownerApi.delete(id)
      await fetchOwners()
    } catch (err) {
      error.value = 'Ошибка удаления владельца'
      throw err
    } finally {
      loading.value = false
    }
  }

  const changePage = (newPage) => {
    if (newPage >= 0 && newPage < totalPages.value) {
      fetchOwners(newPage)
    }
  }

  return {
    owners,
    loading,
    error,
    page,
    size,
    totalElements,
    totalPages,
    fetchOwners,
    searchOwners,
    createOwner,
    updateOwner,
    deleteOwner,
    changePage,
  }
})
