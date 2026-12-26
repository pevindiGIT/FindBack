import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

// A new page should start at the top. #anchors keep their own scroll target.
export default function ScrollToTop() {
  const { pathname, hash } = useLocation()

  useEffect(() => {
    if (!hash) window.scrollTo(0, 0)
  }, [pathname, hash])

  return null
}
