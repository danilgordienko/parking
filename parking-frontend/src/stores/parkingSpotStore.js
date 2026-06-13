import { defineStore } from 'pinia'
import { ref } from 'vue'
import { parkingSpotApi } from '@/api/parkingSpotApi'

export const useParkingSpotStore = defineStore('parkingSpots', () => {
  const spots = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchSpots = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await parkingSpotApi.getAll()
      spots.value = response.data.parking_spots || []
    } catch (err) {
      error.value = 'Ошибка загрузки мест'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const fetchSpotsWithStatus = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await parkingSpotApi.getAllWithStatus()
      spots.value = response.data.parking_spots || []
    } catch {
      error.value = 'Ошибка загрузки статуса мест'
    } finally {
      loading.value = false
    }
  }

  const createSpot = async (spotData) => {
    loading.value = true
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

  return {
    spots,
    loading,
    error,
    fetchSpots,
    fetchSpotsWithStatus,
    createSpot,
    updateSpot,
    deleteSpot,
  }
})
