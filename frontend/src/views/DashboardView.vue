<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useComponentStore } from '@/stores/component'

const store = useComponentStore()
const searchQuery = ref('')
const toasts = ref<{id: number, message: string, type: 'warning' | 'error'}[]>([])
let toastId = 0

onMounted(() => {
  store.fetchComponents()
})

const addToast = (message: string, type: 'warning' | 'error' = 'warning') => {
  const id = toastId++
  toasts.value.push({ id, message, type })
  setTimeout(() => {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }, 5000)
}

watch(() => store.components, (newComponents, oldComponents) => {
  if (!oldComponents || oldComponents.length === 0) return
  
  newComponents.forEach(comp => {
    const old = oldComponents.find(c => c.id === comp.id)
    if (old && old.quantity >= 5 && comp.quantity < 5) {
      addToast(`Low stock alert: ${comp.name} has dropped below 5 items!`, 'warning')
    }
  })
}, { deep: true })

const updateQuantity = async (id: string, currentQty: number, change: number) => {
  const newQty = currentQty + change
  if (newQty < 0) return
  try {
    await store.updateStock(id, newQty)
  } catch (e: any) {
    addToast(e.message || 'Error updating stock', 'error')
  }
}
</script>

<template>
  <div class="dashboard">
    <header class="header">
      <div class="header-content">
        <h1>Inventory Dashboard</h1>
        <div class="search-bar">
          <input 
            type="text" 
            v-model="searchQuery" 
            placeholder="Search by name or reference..."
            class="search-input"
          />
        </div>
      </div>
    </header>

    <main class="content">
      <div v-if="store.loading" class="loading-state">
        <div class="spinner"></div>
        <p>Loading inventory...</p>
      </div>
      
      <div v-else-if="store.error" class="error-state">
        <p>{{ store.error }}</p>
        <button @click="store.fetchComponents()" class="retry-btn">Retry</button>
      </div>

      <div v-else class="grid">
        <div 
          v-for="item in store.searchComponents(searchQuery)" 
          :key="item.id" 
          class="card"
          :class="{ 'low-stock': item.quantity < 5, 'out-of-stock': item.quantity === 0 }"
        >
          <div class="card-header">
            <h3>{{ item.name }}</h3>
            <span class="ref-badge">{{ item.reference }}</span>
          </div>
          <div class="card-body">
            <div class="stock-info">
              <span class="qty-label">Available Stock</span>
              <span class="qty-value" :class="{'text-danger': item.quantity < 5}">
                {{ item.quantity }}
              </span>
            </div>
            <div class="stock-controls">
              <button 
                @click="updateQuantity(item.id, item.quantity, -1)" 
                :disabled="item.quantity === 0"
                class="btn-icon minus"
              >-</button>
              <button @click="updateQuantity(item.id, item.quantity, 1)" class="btn-icon plus">+</button>
            </div>
          </div>
        </div>
        
        <div v-if="store.searchComponents(searchQuery).length === 0" class="empty-state">
          <p>No components found.</p>
        </div>
      </div>
    </main>

    <!-- Toast Notifications -->
    <div class="toast-container">
      <div 
        v-for="toast in toasts" 
        :key="toast.id" 
        class="toast"
        :class="`toast-${toast.type}`"
      >
        {{ toast.message }}
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: var(--surface-color);
  padding: 1.5rem 2rem;
  border-bottom: 1px solid rgba(255,255,255,0.05);
  position: sticky;
  top: 0;
  z-index: 10;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 2rem;
}

h1 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--primary-color);
  text-shadow: 0 2px 10px rgba(99, 102, 241, 0.2);
}

.search-bar {
  flex: 1;
  max-width: 400px;
}

.search-input {
  width: 100%;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  border: 1px solid rgba(255,255,255,0.1);
  background-color: rgba(0,0,0,0.2);
  color: var(--text-primary);
  font-size: 0.95rem;
  transition: all 0.3s ease;
}

.search-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.2);
}

.content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.card {
  background-color: var(--surface-color);
  border-radius: 12px;
  padding: 1.5rem;
  border: 1px solid rgba(255,255,255,0.05);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background-color: var(--success-color);
  transition: background-color 0.3s ease;
}

.card.low-stock::before { background-color: #f59e0b; }
.card.out-of-stock::before { background-color: var(--danger-color); }

.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

.card-header h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 500;
}

.ref-badge {
  font-size: 0.75rem;
  padding: 0.25rem 0.5rem;
  background-color: rgba(255,255,255,0.1);
  border-radius: 4px;
  color: var(--text-secondary);
}

.card-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: auto;
}

.stock-info {
  display: flex;
  flex-direction: column;
}

.qty-label {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin-bottom: 0.25rem;
}

.qty-value {
  font-size: 1.75rem;
  font-weight: 600;
}

.text-danger { color: #f59e0b; }
.out-of-stock .text-danger { color: var(--danger-color); }

.stock-controls {
  display: flex;
  gap: 0.5rem;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: rgba(255,255,255,0.05);
  color: var(--text-primary);
}

.btn-icon:hover:not(:disabled) {
  background-color: rgba(255,255,255,0.15);
}

.btn-icon.plus:hover { color: var(--success-color); }
.btn-icon.minus:hover { color: var(--danger-color); }
.btn-icon:disabled { opacity: 0.5; cursor: not-allowed; }

/* States */
.loading-state, .error-state, .empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
  text-align: center;
  color: var(--text-secondary);
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255,255,255,0.1);
  border-radius: 50%;
  border-top-color: var(--primary-color);
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.retry-btn {
  margin-top: 1rem;
  padding: 0.5rem 1.5rem;
  border-radius: 6px;
  border: none;
  background-color: var(--primary-color);
  color: white;
  cursor: pointer;
  font-weight: 500;
}

/* Toast System */
.toast-container {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  z-index: 100;
}

.toast {
  padding: 1rem 1.5rem;
  border-radius: 8px;
  background-color: var(--surface-color);
  color: white;
  box-shadow: 0 4px 15px rgba(0,0,0,0.3);
  font-size: 0.95rem;
  animation: slideIn 0.3s ease forwards;
  border-left: 4px solid transaprent;
}

.toast-warning { border-left-color: #f59e0b; }
.toast-error { border-left-color: var(--danger-color); }

@keyframes slideIn {
  from { transform: translateX(100%); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: stretch;
    gap: 1rem;
  }
  .search-bar { max-width: 100%; }
}
</style>
