<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const isScrolled = ref(false)

const navItems = [
  { path: '/', label: '首页' },
  { path: '/create', label: '创建简历' },
  { path: '/history', label: '历史简历' }
]

const isHome = computed(() => route.path === '/')

if (typeof window !== 'undefined') {
  window.addEventListener('scroll', () => {
    isScrolled.value = window.scrollY > 20
  })
}
</script>

<template>
  <div class="app-layout">
    <header class="app-header" :class="{ scrolled: isScrolled, transparent: isHome && !isScrolled }">
      <div class="header-inner page-container">
        <router-link to="/" class="logo">
          <span class="logo-icon">&#9670;</span>
          <span class="logo-text">ResumeCraft</span>
        </router-link>
        <nav class="main-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: route.path === item.path }"
          >
            {{ item.label }}
          </router-link>
        </nav>
      </div>
    </header>

    <main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="app-footer">
      <div class="page-container footer-inner">
        <span class="footer-brand">ResumeCraft</span>
        <span class="footer-copy">&copy; 2026 AI Resume Generator</span>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-light);
  transition: all var(--transition);
}

.app-header.scrolled {
  box-shadow: var(--shadow-sm);
}

.app-header.transparent {
  background: transparent;
  border-bottom-color: transparent;
}

.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: var(--text-primary);
}

.logo-icon {
  color: var(--accent);
  font-size: 20px;
}

.logo-text {
  font-family: var(--font-sans);
  font-weight: 700;
  font-size: 18px;
  letter-spacing: -0.5px;
}

.main-nav {
  display: flex;
  gap: 8px;
}

.nav-link {
  padding: 6px 16px;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  text-decoration: none;
  transition: all var(--transition);
}

.nav-link:hover {
  color: var(--text-primary);
  background: var(--bg-tertiary);
}

.nav-link.active {
  color: var(--accent);
  background: var(--accent-light);
}

.app-main {
  flex: 1;
  padding-top: 64px;
}

.app-footer {
  border-top: 1px solid var(--border-light);
  padding: 24px 0;
}

.footer-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-brand {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-secondary);
}

.footer-copy {
  font-size: 13px;
  color: var(--text-tertiary);
}
</style>
