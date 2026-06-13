import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ownerApi } from '@/api/ownerApi'

export const useOwnerStore = defineStore('owners', () => {
  const owners = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchOwners = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await ownerApi.getAll()
      owners.value = response.data.owners || []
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
    try {
      const response = await ownerApi.search(name)
      owners.value = response.data ? [response.data] : []
    } catch (err) {
      if (err.response?.status === 404) {
        owners.value = []
      } else {
        error.value = 'Ошибка поиска'
      }
    } finally {
      loading.value = false
    }
  }

  const createOwner = async (ownerData) => {
    loading.value = true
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

  return {
    owners,
    loading,
    error,
    fetchOwners,
    searchOwners,
    createOwner,
    updateOwner,
    deleteOwner,
  }
})
