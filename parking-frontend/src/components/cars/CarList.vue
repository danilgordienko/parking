<script setup>
import { ref, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useCarStore } from '@/stores/carStore'
import CarForm from './CarForm.vue'
import Pagination from '@/components/common/Pagination.vue'

const carStore = useCarStore()
const { cars, loading, error, page, totalPages, totalElements } = storeToRefs(carStore)

const dialogVisible = ref(false)
const selectedCar = ref(null)
const searchNumber = ref('')
let searchTimeout = null

onMounted(() => {
  carStore.fetchCars()
})

const handleSearch = () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    carStore.searchCars(searchNumber.value)
  }, 300)
}

const handleCreate = () => {
  selectedCar.value = null
  dialogVisible.value = true
}

const handleEdit = (car) => {
  selectedCar.value = { ...car }
  dialogVisible.value = true
}

const handleDelete = async (car) => {
  if (confirm(`Удалить автомобиль "${car.number}"?`)) {
    await carStore.deleteCar(car.id)
  }
}

const handleSave = async (carData) => {
  if (carData.id) {
    await carStore.updateCar(carData.id, carData)
  } else {
    await carStore.createCar(carData)
  }
  dialogVisible.value = false
}

const changePage = (newPage) => {
  carStore.changePage(newPage)
}
</script>

<template>
  <div class="car-list">
    <div class="toolbar">
      <input
        v-model="searchNumber"
        type="text"
        placeholder="Поиск по номеру..."
        class="search-input"
        @input="handleSearch"
      />
      <button class="btn btn-primary" @click="handleCreate">+ Добавить автомобиль</button>
    </div>

    <div v-if="loading" class="loading">Загрузка...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="cars.length === 0" class="empty">Нет данных</div>
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Владелец</th>
          <th>Номер</th>
          <th>Марка</th>
          <th>Действия</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="car in cars" :key="car.id">
          <td>{{ car.id }}</td>
          <td>{{ car.owner }}</td>
          <td>{{ car.number }}</td>
          <td>{{ car.brand }}</td>
          <td>
            <button class="btn-icon" @click="handleEdit(car)">Изменить</button>
            <button class="btn-icon btn-danger" @click="handleDelete(car)">Удалить</button>
          </td>
        </tr>
      </tbody>
    </table>

    <Pagination
      :current-page="page"
      :total-pages="totalPages"
      :total-elements="totalElements"
      @page-change="changePage"
    />

    <CarForm v-model:visible="dialogVisible" :car="selectedCar" @save="handleSave" />
  </div>
</template>

<style scoped>
.car-list {
  background: white;
  border-radius: 8px;
  padding: 1rem;
}

.toolbar {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.search-input {
  flex: 1;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.875rem;
}

.search-input:focus {
  outline: none;
  border-color: #3b82f6;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-primary:hover {
  background: #2563eb;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}

.data-table th {
  background: #f9fafb;
  font-weight: 600;
}

.btn-icon {
  padding: 0.25rem 0.5rem;
  margin: 0 0.25rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.875rem;
  color: #3b82f6;
}

.btn-icon:hover {
  text-decoration: underline;
}

.btn-danger {
  color: #ef4444;
}

.loading,
.error,
.empty {
  text-align: center;
  padding: 2rem;
}

.error {
  color: #ef4444;
}

.empty {
  color: #9ca3af;
}
</style>
