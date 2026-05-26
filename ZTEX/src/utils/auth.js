const TOKEN_KEY = 'ZTEX_ACCESS_TOKEN'
const PROFILE_KEY = 'ZTEX_USER_PROFILE'
const PROFILE_EVENT = 'ztex-user-profile-changed'

export function getToken() {
  return window.localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  window.localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  window.localStorage.removeItem(TOKEN_KEY)
}

export function getUserProfile() {
  const raw = window.localStorage.getItem(PROFILE_KEY)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw)
  } catch (error) {
    window.localStorage.removeItem(PROFILE_KEY)
    return null
  }
}

export function setUserProfile(profile) {
  window.localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
  window.dispatchEvent(new CustomEvent(PROFILE_EVENT, { detail: profile }))
}

export function removeUserProfile() {
  window.localStorage.removeItem(PROFILE_KEY)
  window.dispatchEvent(new CustomEvent(PROFILE_EVENT, { detail: null }))
}

export function updateUserProfile(patch) {
  const current = getUserProfile() || {}
  const nextProfile = {
    ...current,
    ...patch
  }
  setUserProfile(nextProfile)
  return nextProfile
}

export function getUserProfileEventName() {
  return PROFILE_EVENT
}
