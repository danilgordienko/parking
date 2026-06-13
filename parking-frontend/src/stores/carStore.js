import { defineStore } from 'pinia'
import { ref } from 'vue'
import { carApi } from '@/api/carApi'

export const useCarStore = defineStore('cars', () => {
  const cars = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchCars = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await carApi.getAll()
      cars.value = response.data.cars || []
    } catch (err) {
      error.value = 'Ошибка загрузки автомобилей'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const searchCars = async (number) => {
    if (!number) {
      await fetchCars()
      return
    }
    loading.value = true
    try {
      const response = await carApi.search(number)
      cars.value = response.data ? [response.data] : []
    } catch (err) {
      if (err.response?.status === 404) {
        cars.value = []
      } else {
        error.value = 'Ошибка поиска'
      }
    } finally {
      loading.value = false
    }
  }

  const createCar = async (carData) => {
    loading.value = true
    try {
      const response = await carApi.create(carData)
      await fetchCars()
      return response.data
    } catch (err) {
      error.value = 'Ошибка создания автомобиля'
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateCar = async (id, carData) => {
    loading.value = true
    try {
      const response = await carApi.update(id, carData)
      await fetchCars()
      return response.data
    } catch (err) {
      error.value = 'Ошибка обновления автомобиля'
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteCar = async (id) => {
    loading.value = true
    try {
      await carApi.delete(id)
      await fetchCars()
    } catch (err) {
      error.value = 'Ошибка удаления автомобиля'
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    cars,
    loading,
    error,
    fetchCars,
    searchCars,
    createCar,
    updateCar,
    deleteCar,
  }
})
