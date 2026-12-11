
<template>
  <div
    class="ai-markdown"
    v-html="renderedContent"
  />
</template>

<script setup>
import { computed } from 'vue'
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

const markdown = new MarkdownIt({
  html: false,
  linkify: true,
  typographer: true,
  breaks: false
})

// Prevent automatic loading of external images.
markdown.disable('image')

const renderedContent = computed(() => {
  return DOMPurify.sanitize(
    markdown.render(props.content || ''),
    {
      USE_PROFILES: {
        html: true
      }
    }
  )
})
</script>

<style scoped>
.ai-markdown {
  font-family: var(--tx-font-body, inherit);
  font-size: 14px;
  line-height: 1.85;
  color: var(--tx-text-primary);
  overflow-wrap: anywhere;
  white-space: normal;
}

/* Paragraphs */

.ai-markdown :deep(p) {
  margin: 0 0 14px;
}

.ai-markdown :deep(p:last-child) {
  margin-bottom: 0;
}

/* Headings */

.ai-markdown :deep(h1),
.ai-markdown :deep(h2),
.ai-markdown :deep(h3),
.ai-markdown :deep(h4) {
  font-weight: 650;
  line-height: 1.45;
  color: var(--tx-text-primary);
  margin: 24px 0 12px;
}

.ai-markdown :deep(h1) {
  font-size: 23px;
}

.ai-markdown :deep(h2) {
  font-size: 20px;
}

.ai-markdown :deep(h3) {
  font-size: 17px;
}

.ai-markdown :deep(h4) {
  font-size: 15px;
}

.ai-markdown :deep(:first-child) {
  margin-top: 0;
}

/* Bold and italic */

.ai-markdown :deep(strong) {
  font-weight: 650;
  color: var(--tx-text-primary);
}

.ai-markdown :deep(em) {
  font-style: italic;
}

/* Lists */

.ai-markdown :deep(ul),
.ai-markdown :deep(ol) {
  padding-left: 24px;
  margin: 12px 0 18px;
}

.ai-markdown :deep(ul) {
  list-style-type: disc;
}

.ai-markdown :deep(ol) {
  list-style-type: decimal;
}

.ai-markdown :deep(li) {
  padding-left: 3px;
  margin-bottom: 8px;
}

.ai-markdown :deep(li::marker) {
  color: var(--tx-accent);
}

.ai-markdown :deep(li p) {
  margin: 0 0 6px;
}

.ai-markdown :deep(li ul),
.ai-markdown :deep(li ol) {
  margin: 6px 0 10px;
}

/* Inline code */

.ai-markdown :deep(code) {
  padding: 3px 6px;
  border-radius: 5px;
  background: var(--tx-surface);
  color: var(--tx-action);
  font-family: Consolas, monospace;
  font-size: 0.9em;
}

/* Code blocks */

.ai-markdown :deep(pre) {
  margin: 16px 0;
  padding: 18px;
  overflow-x: auto;
  border-radius: 12px;
  border: 1px solid var(--tx-border);
  background: var(--tx-surface);
}

.ai-markdown :deep(pre code) {
  padding: 0;
  background: transparent;
  color: var(--tx-text-primary);
  white-space: pre;
}

/* Tables */

.ai-markdown :deep(table) {
  display: block;
  width: 100%;
  overflow-x: auto;
  border-collapse: collapse;
  margin: 18px 0;
  font-size: 13px;
}

.ai-markdown :deep(th),
.ai-markdown :deep(td) {
  padding: 11px 14px;
  border: 1px solid var(--tx-border);
  text-align: left;
  vertical-align: top;
}

.ai-markdown :deep(th) {
  background: var(--tx-surface);
  font-weight: 650;
}

.ai-markdown :deep(tr:nth-child(even)) {
  background: var(--tx-background);
}

/* Blockquotes */

.ai-markdown :deep(blockquote) {
  margin: 16px 0;
  padding: 12px 16px;
  border-left: 3px solid var(--tx-accent);
  background: var(--tx-surface);
  border-radius: 0 8px 8px 0;
  color: var(--tx-text-muted);
}

/* Links */

.ai-markdown :deep(a) {
  color: var(--tx-action);
  text-decoration: underline;
  text-underline-offset: 3px;
}

/* Dividers */

.ai-markdown :deep(hr) {
  border: none;
  border-top: 1px solid var(--tx-border);
  margin: 22px 0;
}
</style>