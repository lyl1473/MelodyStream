import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/pages/HomePage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/discover',
      name: 'discover',
      component: () => import('@/pages/discover/DiscoverPage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/discover/playlist/:id',
      name: 'playlist-detail',
      component: () => import('@/pages/discover/PlaylistDetailPage.vue'),
      meta: { transition: 'slide' },
    },
    {
      path: '/discover/charts',
      name: 'charts',
      component: () => import('@/pages/discover/ChartsPage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/artists',
      name: 'artists',
      component: () => import('@/pages/artists/ArtistsPage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/artists/:id',
      name: 'artist-detail',
      component: () => import('@/pages/artists/ArtistDetailPage.vue'),
      meta: { transition: 'slide' },
    },
    {
      path: '/albums/:id',
      name: 'album-detail',
      component: () => import('@/pages/albums/AlbumDetailPage.vue'),
      meta: { transition: 'slide' },
    },
    {
      path: '/search',
      name: 'search',
      component: () => import('@/pages/search/SearchPage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/favorites',
      name: 'favorites',
      component: () => import('@/pages/favorites/FavoritesPage.vue'),
      meta: { requiresAuth: true, transition: 'fade' },
    },
    {
      path: '/history',
      name: 'history',
      component: () => import('@/pages/history/HistoryPage.vue'),
      meta: { requiresAuth: true, transition: 'fade' },
    },
    {
      path: '/ai/playlist',
      name: 'ai-playlist',
      component: () => import('@/pages/ai/SmartPlaylistPage.vue'),
      meta: { transition: 'fade' },
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('@/pages/settings/SettingsPage.vue'),
      meta: { requiresAuth: true, transition: 'fade' },
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/pages/ProfilePage.vue'),
      meta: { requiresAuth: true, transition: 'fade' },
    },
  ],
})

router.beforeEach((to, _from, next) => {
  if (to.meta.requiresAuth && !localStorage.getItem('token')) {
    next({ name: 'home' })
  } else {
    next()
  }
})

export default router
