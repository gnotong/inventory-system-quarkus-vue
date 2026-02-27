import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface Category {
    id: string
    label: string
    description: string
}

export interface ComponentItem {
    id: string
    name: string
    reference: string
    quantity: number
    category?: Category
}

export const useComponentStore = defineStore('component', () => {
    const components = ref<ComponentItem[]>([])
    const loading = ref(false)
    const error = ref<string | null>(null)

    const fetchComponents = async (categoryId?: number) => {
        loading.value = true
        try {
            let url = '/components'
            if (categoryId) {
                url += `?categoryId=${categoryId}`
            }
            const response = await fetch(url)
            if (!response.ok) throw new Error('Failed to fetch components')
            components.value = await response.json()
        } catch (e: any) {
            error.value = e.message
        } finally {
            loading.value = false
        }
    }

    const updateStock = async (id: string, newQuantity: number) => {
        try {
            const response = await fetch(`/components/${id}/stock`, {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ quantity: newQuantity })
            })
            if (!response.ok) throw new Error('Failed to update stock')

            const updatedComponent = await response.json()
            const index = components.value.findIndex(c => c.id === id)
            if (index !== -1) {
                components.value[index] = updatedComponent
            }
        } catch (e: any) {
            error.value = e.message
            throw e
        }
    }

    const searchComponents = computed(() => {
        return (query: string) => {
            if (!query) return components.value
            const lowerQuery = query.toLowerCase()
            return components.value.filter(c =>
                c.name.toLowerCase().includes(lowerQuery) ||
                c.reference.toLowerCase().includes(lowerQuery)
            )
        }
    })

    return { components, loading, error, fetchComponents, updateStock, searchComponents }
})
