<script setup>
import { ref, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useParkingSpotStore } from '@/stores/parkingSpotStore'
import SpotForm from './SpotForm.vue'
import Pagination from '@/components/common/Pagination.vue'

const spotStore = useParkingSpotStore()
const { spots, loading, error, page, totalPages } = storeToRefs(spotStore)

const dialogVisible = ref(false)
const selectedSpot = ref(null)

onMounted(() => {
  spotStore.fetchSpots()
})

const handleCreate = () => {
  selectedSpot.value = null
  dialogVisible.value = true
}

const handleEdit = (spot) => {
  selectedSpot.value = { ...spot }
  dialogVisible.value = true
}

const handleDelete = async (spot) => {
  if (confirm(`Удалить место "${spot.number}"?`)) {
    await spotStore.deleteSpot(spot.id)
  }
}

const handleSave = async (spotData) => {
  if (spotData.id) {
    await spotStore.updateSpot(spotData.id, spotData)
  } else {
    await spotStore.createSpot(spotData)
  }
  dialogVisible.value = false
}

const changePage = (newPage) => {
  spotStore.changePage(newPage)
}
</script>

<template>
  <div class="spot-list">
    <div class="toolbar">
      <button class="btn btn-primary" @click="handleCreate">+ Добавить место</button>
    </div>

    <div v-if="loading" class="loading">Загрузка...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="spots.length === 0" class="empty">Нет данных</div>
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Номер места</th>
          <th>Статус</th>
          <th>Действия</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="spot in spots" :key="spot.id">
          <td>{{ spot.id }}</td>
          <td>{{ spot.number }}</td>
          <td>
            <span :class="['status-badge', spot.occupied ? 'status-occupied' : 'status-free']">
              {{ spot.occupied ? 'Занято' : 'Свободно' }}
            </span>
          </td>
          <td>
            <button class="btn-icon" @click="handleEdit(spot)">Изменить</button>
            <button class="btn-icon btn-danger" @click="handleDelete(spot)">Удалить</button>
          </td>
        </tr>
      </tbody>
    </table>

    <Pagination :current-page="page" :total-pages="totalPages" @page-change="changePage" />

    <SpotForm v-model:visible="dialogVisible" :spot="selectedSpot" @save="handleSave" />
  </div>
</template>

<style scoped>
.spot-list {
  background: white;
  border-radius: 8px;
  padding: 1rem;
}

.toolbar {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  justify-content: flex-end;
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

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.5rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
}

.status-free {
  background: #d1fae5;
  color: #065f46;
}

.status-occupied {
  background: #fee2e2;
  color: #991b1b;
}
</style>
