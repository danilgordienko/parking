<script setup>
import { ref, computed, onMounted } from 'vue'
import { useOwnerStore } from '@/stores/ownerStore'
import { useCarStore } from '@/stores/carStore'
import { useParkingSpotStore } from '@/stores/parkingSpotStore'
import OwnerList from '@/components/owners/OwnerList.vue'
import CarList from '@/components/cars/CarList.vue'
import SpotList from '@/components/spots/SpotList.vue'

const ownerStore = useOwnerStore()
const carStore = useCarStore()
const spotStore = useParkingSpotStore()

const activeTab = ref('owners')

const tabs = computed(() => [
  { key: 'owners', label: 'Владельцы', count: ownerStore.totalElements || 0 },
  { key: 'cars', label: 'Автомобили', count: carStore.totalElements || 0 },
  { key: 'spots', label: 'Места', count: spotStore.totalElements || 0 },
])

onMounted(async () => {
  await Promise.all([ownerStore.fetchOwners(), carStore.fetchCars(), spotStore.fetchSpots()])
})
</script>

<template>
  <div class="registry">
    <h1 class="registry__title">Учёт автостоянки</h1>

    <div class="tabs">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
        <span class="tab__count">{{ tab.count }}</span>
      </button>
    </div>

    <div class="tab-content">
      <div v-if="activeTab === 'owners'" class="tab-pane">
        <OwnerList />
      </div>

      <div v-else-if="activeTab === 'cars'" class="tab-pane">
        <CarList />
      </div>

      <div v-else-if="activeTab === 'spots'" class="tab-pane">
        <SpotList />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* стили остаются как были */
.registry {
  padding: 1.5rem;
}

.registry__title {
  margin: 0 0 1.5rem 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #1f2937;
}

.tabs {
  display: flex;
  gap: 0.5rem;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 1.5rem;
}

.tab {
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  color: #6b7280;
  cursor: pointer;
  position: relative;
  transition: all 0.2s;
}

.tab:hover {
  color: #374151;
}

.tab.active {
  color: #3b82f6;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 2px;
  background: #3b82f6;
}

.tab__count {
  display: inline-block;
  margin-left: 0.5rem;
  padding: 0.125rem 0.375rem;
  background: #e5e7eb;
  border-radius: 9999px;
  font-size: 0.75rem;
  color: #6b7280;
}

.tab.active .tab__count {
  background: #dbeafe;
  color: #3b82f6;
}

.tab-pane {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
