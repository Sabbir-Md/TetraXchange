<template>
  <section class="ai-chat">

    <header class="chat-header">
      <div class="chat-heading">
        <div class="assistant-icon">
          <Sparkles :size="24" />
        </div>

        <div>
          <h2>AI Assistant</h2>
          <p>Your intelligent marketplace companion</p>
        </div>
      </div>

      <button
        class="new-chat"
        :disabled="aiStore.loading"
        @click="newConversation"
      >
        <Plus :size="17" />
        New Chat
      </button>
    </header>

    <div ref="messageArea" class="message-area">

      <!-- Welcome Screen -->
      <div
        v-if="!aiStore.messages.length"
        class="welcome"
      >
        <div class="welcome-icon">
          <Sparkles :size="36" />
        </div>

        <span class="eyebrow">
          POWERED BY TETRAXCHANGE AI
        </span>

        <h1>How can I help you today?</h1>

        <p>
          Discover products, improve your listings,
          explore trading opportunities and shop smarter.
        </p>

        <div class="suggestions">
          <button
            v-for="item in suggestions"
            :key="item.title"
            class="suggestion"
            @click="message = item.prompt"
          >
            <component :is="item.icon" :size="22" />

            <strong>{{ item.title }}</strong>

            <span>{{ item.description }}</span>
          </button>
        </div>
      </div>

      <!-- Conversation -->
      <div
        v-for="(item, index) in aiStore.messages"
        :key="index"
        class="message-row"
        :class="item.role"
      >
        <div class="message-avatar">
          <Sparkles
            v-if="item.role === 'assistant'"
            :size="19"
          />

          <UserRound v-else :size="19" />
        </div>

        <div class="message-content">
          <span class="message-author">
            {{ item.role === 'assistant'
              ? 'TetraXchange AI'
              : 'You' }}
          </span>

         <div class="message-bubble">

            <AiMarkdown
                v-if="item.role === 'assistant'"
                :content="item.content"
            />

            <span v-else>
                {{ item.content }}
            </span>

            </div>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="aiStore.loading" class="thinking">
        <LoaderCircle :size="20" class="spinner" />
        AI is thinking...
      </div>

    </div>

    <!-- Error -->
    <div v-if="aiStore.error" class="chat-error">
      {{ aiStore.error }}
    </div>

    <!-- Input -->
    <footer class="chat-footer">
      <form class="composer" @submit.prevent="send">

        <textarea
          v-model="message"
          rows="2"
          maxlength="4000"
          placeholder="Ask TetraXchange AI anything..."
          :disabled="aiStore.loading"
          @keydown.enter.exact.prevent="send"
        />

        <button
          type="submit"
          class="send-button"
          :disabled="!message.trim() || aiStore.loading"
          aria-label="Send message"
        >
          <LoaderCircle
            v-if="aiStore.loading"
            :size="21"
            class="spinner"
          />

          <Send v-else :size="21" />
        </button>

      </form>

      <p class="disclaimer">
        AI can make mistakes. Verify important information.
        Do not include passwords or private information.
      </p>
    </footer>

  </section>
</template>

<script setup>
import {
  ref,
  watch,
  nextTick
} from 'vue'

import {
  Sparkles,
  Plus,
  Send,
  UserRound,
  LoaderCircle,
  Search,
  Tag,
  ArrowLeftRight,
  ShieldCheck
} from 'lucide-vue-next'

import { useAiStore } from '../stores/aiStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import AiMarkdown from './AiMarkdown.vue'

const aiStore = useAiStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()

const message = ref('')
const messageArea = ref(null)

const suggestions = [
  {
    title: 'Find a product',
    description: 'Get help choosing your next purchase',
    prompt: 'Help me choose a second-hand laptop.',
    icon: Search
  },
  {
    title: 'Sell smarter',
    description: 'Improve your marketplace listings',
    prompt: 'How can I create an attractive product listing?',
    icon: Tag
  },
  {
    title: 'Explore trading',
    description: 'Discover better exchange opportunities',
    prompt: 'How can I evaluate a fair product exchange?',
    icon: ArrowLeftRight
  },
  {
    title: 'Shop safely',
    description: 'Learn how to avoid marketplace scams',
    prompt: 'What are common marketplace scam warning signs?',
    icon: ShieldCheck
  }
]

async function send() {
  const text = message.value.trim()

  if (
    !text ||
    aiStore.loading ||
    !authStore.isAuthenticated ||
    !accountStore.userId
  ) return

  const sessionVersion = authStore.sessionVersion

  message.value = ''

  const result = await aiStore.sendMessage({
    userId: accountStore.userId,
    message: text
  })

  if (sessionVersion !== authStore.sessionVersion) {
    return
  }

  if (!result) {
    message.value = text
  }
}

function newConversation() {
  aiStore.startNewConversation()
  message.value = ''
}

watch(
  () => [
    aiStore.messages.length,
    aiStore.loading
  ],
  async () => {
    await nextTick()

    if (messageArea.value) {
      messageArea.value.scrollTop =
        messageArea.value.scrollHeight
    }
  }
)
</script>

<style scoped>
.ai-chat {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 650px;
  height: min(780px, 80vh);
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 20px;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-bottom: 1px solid var(--tx-border);
}

.chat-heading {
  display: flex;
  align-items: center;
  gap: 12px;
}

.assistant-icon,
.welcome-icon {
  display: grid;
  place-items: center;
  background: var(--tx-surface);
  color: var(--tx-action);
  border-radius: 16px;
}

.assistant-icon {
  width: 46px;
  height: 46px;
}

.chat-heading h2 {
  margin: 0 0 4px;
  font-size: 18px;
  color: var(--tx-text-primary);
}

.chat-heading p {
  margin: 0;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.new-chat {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 10px 14px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: transparent;
  color: var(--tx-text-primary);
  cursor: pointer;
}

.message-area {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 28px;
}

.welcome {
  max-width: 650px;
  margin: 24px auto;
  text-align: center;
}

.welcome-icon {
  width: 76px;
  height: 76px;
  margin: 0 auto 22px;
  border-radius: 24px;
}

.eyebrow {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--tx-accent);
}

.welcome h1 {
  font-family: var(--tx-font-heading);
  font-size: clamp(26px, 3vw, 38px);
  color: var(--tx-text-primary);
  margin: 12px 0;
}

.welcome p {
  font-size: 14px;
  line-height: 1.7;
  color: var(--tx-text-muted);
}

.suggestions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-top: 28px;
}

.suggestion {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 9px;
  padding: 18px;
  text-align: left;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-background);
  color: var(--tx-accent);
  cursor: pointer;
  transition: background .2s, transform .2s;
}

.suggestion:hover {
  background: var(--tx-surface);
  transform: translateY(-2px);
}

.suggestion strong {
  font-size: 14px;
  color: var(--tx-text-primary);
}

.suggestion span {
  font-size: 12px;
  line-height: 1.5;
  color: var(--tx-text-muted);
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 24px;
}

.message-row.user {
  flex-direction: row-reverse;
}

.message-avatar {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--tx-surface);
  color: var(--tx-action);
}

.user .message-avatar {
  background: var(--tx-accent);
  color: white;
}

.message-content {
  max-width: 85%;
  min-width: 0;
}

.message-author {
  display: block;
  margin-bottom: 6px;
  font-size: 11px;
  color: var(--tx-text-muted);
}

.user .message-author {
  text-align: right;
}

.message-bubble {
  padding: 14px 18px;
  background: var(--tx-background);
  border: 1px solid var(--tx-border);
  border-radius: 4px 16px 16px 16px;
  color: var(--tx-text-primary);
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.user .message-bubble {
  background: var(--tx-surface);
  border-radius: 16px 4px 16px 16px;
}

.thinking {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-accent);
  font-size: 13px;
}

.chat-error {
  margin: 0 24px 12px;
  padding: 12px;
  border-radius: 10px;
  background: var(--tx-background);
  color: var(--tx-danger);
  font-size: 13px;
}

.chat-footer {
  padding: 16px 24px;
  border-top: 1px solid var(--tx-border);
}

.composer {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  padding: 12px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-background);
}

.composer:focus-within {
  border-color: var(--tx-primary);
}

.composer textarea {
  flex: 1;
  min-width: 0;
  resize: none;
  outline: none;
  border: none;
  background: transparent;
  font: inherit;
  font-size: 14px;
  color: var(--tx-text-primary);
}

.send-button {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border: none;
  border-radius: 10px;
  background: var(--tx-action);
  color: var(--tx-on-action);
  cursor: pointer;
}

button:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.disclaimer {
  margin: 10px 0 0;
  text-align: center;
  font-size: 10px;
  color: var(--tx-text-muted);
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 600px) {
  .suggestions {
    grid-template-columns: 1fr;
  }

  .chat-header,
  .message-area,
  .chat-footer {
    padding: 14px;
  }

  .chat-heading p {
    display: none;
  }

  .message-content {
    max-width: 82%;
  }
}

/* Clean assistant response layout */

.message-row.assistant .message-content {
  flex: 1;
  max-width: 92%;
}

.assistant .message-bubble {
  padding: 4px 8px 16px 0;
  background: transparent;
  border: none;
  border-radius: 0;
  white-space: normal;
}

.assistant .message-author {
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 12px;
}

.user .message-bubble {
  white-space: pre-wrap;
  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
}

.message-area {
  scrollbar-width: thin;
  scrollbar-color: var(--tx-border) transparent;
}

.message-area::-webkit-scrollbar {
  width: 6px;
}

.message-area::-webkit-scrollbar-thumb {
  background: var(--tx-border);
  border-radius: 10px;
}
</style>