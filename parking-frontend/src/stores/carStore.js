import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { carApi } from '@/api/carApi'

export const useCarStore = defineStore('cars', () => {
  const cars = ref([])
  const loading = ref(false)
  const error = ref(null)

  const page = ref(0)
  const size = ref(10)
  const totalElements = ref(0)

  const totalPages = computed(() => {
    if (totalElements.value === 0) return 0
    return Math.ceil(totalElements.value / size.value)
  })

  const fetchCars = async (newPage = page.value) => {
    loading.value = true
    error.value = null
    try {
      const response = await carApi.getAll(newPage, size.value)

      if (response.data?.content) {
        cars.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        page.value = newPage
      } else if (Array.isArray(response.data)) {
        cars.value = response.data
        totalElements.value = response.data.length
        page.value = 0
      } else if (response.data?.cars) {
        cars.value = response.data.cars || []
        totalElements.value = cars.value.length
        page.value = 0
      } else {
        cars.value = []
        totalElements.value = 0
      }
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
    error.value = null
    try {
      const response = await carApi.search(number)
      if (response.data) {
        cars.value = [response.data]
        totalElements.value = 1
        page.value = 0
      } else {
        cars.value = []
        totalElements.value = 0
      }
    } catch (err) {
      if (err.response?.status === 404) {
        cars.value = []
        totalElements.value = 0
      } else {
        error.value = 'Ошибка поиска'
      }
    } finally {
      loading.value = false
    }
  }

  const createCar = async (carData) => {
    loading.value = true
    error.value = null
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
    error.value = null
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
    error.value = null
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

  const changePage = (newPage) => {
    if (newPage >= 0 && newPage < totalPages.value) {
      fetchCars(newPage)
    }
  }

  return {
    cars,
    loading,
    error,
    page,
    size,
    totalElements,
    totalPages,
    fetchCars,
    searchCars,
    createCar,
    updateCar,
    deleteCar,
    changePage,
  }
})
