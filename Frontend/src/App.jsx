
import { useState } from 'react'
import './App.css'
import Dashboard from './Dashboard'

function App() {
  const [repoUrl, setRepoUrl] = useState('')
  const [showDashboard, setShowDashboard] = useState(false)
  const [repository, setRepository] = useState(null)
  const [loading, setLoading] = useState(false)

  const handleAnalyze = async () => {
    const pattern = /^https:\/\/github\.com\/([^/]+)\/([^/]+)\/?$/
    const match = repoUrl.trim().match(pattern)

    if (!match) {
      alert('Please enter a valid GitHub repository URL!')
      return
    }

    const owner = match[1]
    const repo = match[2]

    try {
      setLoading(true)

      const response = await fetch(
        `http://localhost:8080/api/github/repos/${owner}/${repo}`
      )

      if (!response.ok) {
        throw new Error('Repository not found or API error!')
      }

      const data = await response.json()

      setRepository(data)
      setShowDashboard(true)

    } catch (error) {
      alert(error.message)
    } finally {
      setLoading(false)
    }
  }

  if (showDashboard) {
    return <Dashboard repository={repository} />
  }

  return (
    <div className="home-page">

      <nav className="navbar">
        <div className="logo">
          <span className="logo-icon">ϟ</span>
          <h2>ProjectPulse</h2>
        </div>

        <div className="nav-links">
          <a href="#features">Features</a>
          <a href="#about">About</a>
          <button
            className="nav-button"
            onClick={() => document.querySelector('.search-box input')?.focus()}
          >
            Get Started
          </button>
        </div>
      </nav>

      <main className="hero">
        <div className="hero-content">

          <span className="hero-badge">
            ✦ Intelligent Repository Analysis
          </span>

          <h1>
            Understand Your Codebase.
            <span> Discover Your Project's Pulse.</span>
          </h1>

          <p>
            An intelligent GitHub repository analysis platform
            that transforms development activity into clear,
            meaningful insights.
          </p>

          <div className="search-box">
            <span>⌘</span>

            <input
              type="text"
              placeholder="Paste your GitHub repository URL..."
              value={repoUrl}
              onChange={(e) => setRepoUrl(e.target.value)}
            />

            <button onClick={handleAnalyze} disabled={loading}>
              {loading ? 'Analyzing...' : 'Analyze Repository ↗'}
            </button>
          </div>

          <p className="search-hint">
            Supports public GitHub repositories
          </p>

        </div>

        <div className="hero-decoration">
          <div className="pulse-line">〰</div>
          <span>TRACK</span>
          <span>ANALYZE</span>
          <span>UNDERSTAND</span>
        </div>
      </main>

      <section className="features" id="features">
        <h2>Everything you need to understand your repository.</h2>
        <p>Explore your development activity from a new perspective.</p>
      </section>

      <footer id="about">
        © 2026 ProjectPulse. Built for better code insights.
      </footer>

    </div>
  )
}

export default App
