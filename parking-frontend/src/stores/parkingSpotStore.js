import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { parkingSpotApi } from '@/api/parkingSpotApi'

export const useParkingSpotStore = defineStore('parkingSpots', () => {
  const spots = ref([])
  const loading = ref(false)
  const error = ref(null)

  const page = ref(0)
  const size = ref(10)
  const totalElements = ref(0)

  const totalPages = computed(() => {
    if (totalElements.value === 0) return 0
    return Math.ceil(totalElements.value / size.value)
  })

  const freeSpots = ref([])

  const fetchSpots = async (newPage = page.value) => {
    loading.value = true
    error.value = null
    try {
      const response = await parkingSpotApi.getAll(newPage, size.value)

      if (response.data?.content) {
        spots.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        page.value = newPage
      } else if (Array.isArray(response.data)) {
        spots.value = response.data
        totalElements.value = response.data.length
        page.value = 0
      } else if (response.data?.parking_spots) {
        spots.value = response.data.parking_spots || []
        totalElements.value = spots.value.length
        page.value = 0
      } else {
        spots.value = []
        totalElements.value = 0
      }
    } catch (err) {
      error.value = 'Ошибка загрузки мест'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const fetchFreeSpots = async () => {
    try {
      const response = await parkingSpotApi.getAllWithStatus(false, 0, 100)
      freeSpots.value = response.data?.content || []
    } catch (err) {
      console.error('Ошибка загрузки свободных мест:', err)
      freeSpots.value = []
    }
  }

  const createSpot = async (spotData) => {
    loading.value = true
    error.value = null
    try {
      const response = await parkingSpotApi.create(spotData)
      await fetchSpots()
      return response.data
    } catch (err) {
      error.value = 'Ошибка создания места'
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateSpot = async (id, spotData) => {
    loading.value = true
    error.value = null
    try {
      const response = await parkingSpotApi.update(id, spotData)
      await fetchSpots()
      return response.data
    } catch (err) {
      error.value = 'Ошибка обновления места'
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteSpot = async (id) => {
    loading.value = true
    error.value = null
    try {
      await parkingSpotApi.delete(id)
      await fetchSpots()
    } catch (err) {
      error.value = 'Ошибка удаления места'
      throw err
    } finally {
      loading.value = false
    }
  }

  const changePage = (newPage) => {
    if (newPage >= 0 && newPage < totalPages.value) {
      fetchSpots(newPage)
    }
  }

  return {
    spots,
    loading,
    error,
    page,
    size,
    totalElements,
    totalPages,
    freeSpots,
    fetchSpots,
    fetchFreeSpots,
    createSpot,
    updateSpot,
    deleteSpot,
    changePage,
  }
})
