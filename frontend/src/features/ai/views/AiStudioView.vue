<template>
  <main class="ai-studio">

    <section class="studio-heading">
      <div class="studio-label">
        <Sparkles :size="15" />
        INTELLIGENT MARKETPLACE
      </div>

      <h1>TetraXchange AI Studio</h1>

      <p>
        Smarter buying, selling and exchanging,
        powered by artificial intelligence.
      </p>
    </section>

    <div class="studio-layout">

      <aside class="studio-sidebar">

        <div class="sidebar-label">
          AI WORKSPACE
        </div>

        <button
          v-for="tool in tools"
          :key="tool.id"
          class="tool-link"
          :class="{ active: activeTool === tool.id }"
          :disabled="!tool.available || aiStore.loading"
          @click="activeTool = tool.id"
        >
          <component :is="tool.icon" :size="19" />

          <span>{{ tool.label }}</span>
        </button>

        <div class="sidebar-note">
          <Sparkles :size="22" />

          <strong>Make smarter decisions</strong>

          <p>
            AI assistance designed for your
            everyday marketplace experience.
          </p>
        </div>

      </aside>
        <div class="studio-content">

        <AiChat v-if="activeTool === 'chat'" />
        <AiHistory v-else-if="activeTool === 'history'" />
        <AiToolPanel
            v-else
            :key="activeTool"
            :category="activeTool"
        />

        </div>

    </div>

  </main>
</template>

<script setup>
import {
  ref,
  watch,
  onUnmounted
} from 'vue'

import {
  Sparkles,
  MessageCircle,
  Tag,
  Search,
  Image,
  Languages,
  ShieldCheck,
  History,
  ArrowLeftRight
} from 'lucide-vue-next'

import AiChat from '../components/AiChat.vue'

import { useAiStore } from '../stores/aiStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import AiToolPanel from '../components/AiToolPanel.vue'
import AiHistory from '../components/AiHistory.vue'

const aiStore = useAiStore()
const authStore = useAuthStore()

const activeTool = ref('chat')

const tools = [
  {
    id: 'chat',
    label: 'AI Assistant',
    icon: MessageCircle,
    available: true
  },
  {
    id: 'listing',
    label: 'Listing Assistant',
    icon: Tag,
    available: true
  },
  {
    id: 'discovery',
    label: 'Smart Discovery',
    icon: Search,
    available: true
  },
  {
    id: 'image',
    label: 'Image Analysis',
    icon: Image,
    available: true
  },
  {
    id: 'communication',
    label: 'Communication',
    icon: Languages,
    available: true
  },
  {
    id: 'trade',
    label: 'Trade Intelligence',
    icon: ArrowLeftRight,
    available: true
  },
  {
    id: 'safety',
    label: 'Trust & Safety',
    icon: ShieldCheck,
    available: true
  },
  {
    id: 'history',
    label: 'AI History',
    icon: History,
    available: true
  }
]

aiStore.resetSession()

watch(
  () => authStore.sessionVersion,
  () => {
    aiStore.resetSession()
  },
  { flush: 'sync' }
)

onUnmounted(() => {
  aiStore.resetSession()
})
</script>

<style scoped>
.ai-studio {
  max-width: 1440px;
  margin: 0 auto;
  padding: 36px 28px 60px;
  color: var(--tx-text-primary);
}

.studio-heading {
  margin-bottom: 28px;
}

.studio-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--tx-accent);
}

.studio-heading h1 {
  margin: 12px 0;
  font-family: var(--tx-font-heading);
  font-size: clamp(30px, 4vw, 46px);
}

.studio-heading p {
  margin: 0;
  font-size: 14px;
  color: var(--tx-text-muted);
}

.studio-layout {
  display: grid;
  grid-template-columns: 250px minmax(0, 1fr);
  align-items: start;
  gap: 22px;
}

.studio-sidebar {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 20px 14px;
  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 20px;
}

.sidebar-label {
  margin: 4px 12px 16px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.5px;
  color: var(--tx-text-muted);
}

.tool-link {
  display: flex;
  align-items: center;
  gap: 11px;
  width: 100%;
  padding: 14px 12px;
  text-align: left;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--tx-text-primary);
  font: inherit;
  font-size: 13px;
  cursor: pointer;
  transition: background .2s;
}

.tool-link:not(:disabled):hover {
  background: var(--tx-surface-hover);
}

.tool-link.active,
.tool-link.active:hover {
  background: var(--tx-accent);
  color: white;
}

.tool-link:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.sidebar-note {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 24px;
  padding: 18px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-background);
  color: var(--tx-accent);
}

.sidebar-note strong {
  font-size: 13px;
  color: var(--tx-text-primary);
}

.sidebar-note p {
  margin: 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--tx-text-muted);
}

.studio-content {
  min-width: 0;
}

@media (max-width: 900px) {
  .studio-layout {
    grid-template-columns: 1fr;
  }

  .studio-sidebar {
    flex-direction: row;
    overflow-x: auto;
  }

  .tool-link {
    width: auto;
    flex-shrink: 0;
  }

  .sidebar-label,
  .sidebar-note {
    display: none;
  }
}

@media (max-width: 600px) {
  .ai-studio {
    padding: 24px 12px;
  }
}
</style>