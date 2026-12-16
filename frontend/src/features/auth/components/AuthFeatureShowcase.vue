<template>
  <ul class="tx-auth-features" aria-label="Discover TetraXchange features">
    <li class="tx-auth-feature">
      <RefreshCw aria-hidden="true" />
      <div>
        <h2>Swap Studio</h2>
        <p>Trade what you have for something you love.</p>
      </div>
    </li>
    <li class="tx-auth-feature">
      <Gavel aria-hidden="true" />
      <div>
        <h2>Live Auction</h2>
        <p>Discover unique finds and bid in real time.</p>
      </div>
    </li>
    <li class="tx-auth-feature">
      <Sparkles aria-hidden="true" />
      <div>
        <h2>Tetra Intelligence</h2>
        <p>Get smarter recommendations and AI-powered marketplace assistance.</p>
      </div>
    </li>
  </ul>
</template>

<script setup>
import { RefreshCw, Gavel, Sparkles } from 'lucide-vue-next'
</script>
