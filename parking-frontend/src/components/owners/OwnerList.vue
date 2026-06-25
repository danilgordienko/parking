<script setup>
import { ref, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useOwnerStore } from '@/stores/ownerStore'
import OwnerForm from '@/components/owners/OwnerForm.vue'
import Pagination from '@/components/common/Pagination.vue'

const store = useOwnerStore()
const { owners, loading, error, page, totalPages } = storeToRefs(store)

const dialogVisible = ref(false)
const selectedOwner = ref(null)
const searchText = ref('')
let searchTimeout = null

onMounted(() => {
  store.fetchOwners()
})

const handleSearch = () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    store.searchOwners(searchText.value)
  }, 300)
}

const handleCreate = () => {
  selectedOwner.value = null
  dialogVisible.value = true
}

const handleEdit = (owner) => {
  selectedOwner.value = { ...owner }
  dialogVisible.value = true
}

const handleDelete = async (owner) => {
  if (confirm(`Удалить владельца "${owner.full_name}"?`)) {
    await store.deleteOwner(owner.id)
  }
}

const handleSave = async (ownerData) => {
  if (ownerData.id) {
    await store.updateOwner(ownerData.id, ownerData)
  } else {
    await store.createOwner(ownerData)
  }
  dialogVisible.value = false
}

const changePage = (newPage) => {
  store.changePage(newPage)
}
</script>

<template>
  <div class="owner-list">
    <div class="toolbar">
      <input
        v-model="searchText"
        type="text"
        placeholder="Поиск по ФИО..."
        class="search-input"
        @input="handleSearch"
      />
      <button class="btn btn-primary" @click="handleCreate">+ Добавить владельца</button>
    </div>

    <div v-if="loading" class="loading">Загрузка...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="owners.length === 0" class="empty">Нет данных</div>
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>ФИО</th>
          <th>Телефон</th>
          <th>Действия</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="owner in owners" :key="owner.id">
          <td>{{ owner.id }}</td>
          <td>{{ owner.full_name }}</td>
          <td>
            <a :href="`tel:${owner.phone}`" class="phone-link">
              {{ owner.phone }}
            </a>
          </td>
          <td>
            <button class="btn-icon" @click="handleEdit(owner)">Изменить</button>
            <button class="btn-icon btn-danger" @click="handleDelete(owner)">Удалить</button>
          </td>
        </tr>
      </tbody>
    </table>

    <Pagination :current-page="page" :total-pages="totalPages" @page-change="changePage" />

    <OwnerForm v-model:visible="dialogVisible" :owner="selectedOwner" @save="handleSave" />
  </div>
</template>

<style scoped>
.owner-list {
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

.phone-link {
  color: #3b82f6;
  text-decoration: none;
}

.phone-link:hover {
  text-decoration: underline;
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
