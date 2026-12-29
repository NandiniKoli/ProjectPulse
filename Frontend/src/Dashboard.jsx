
import { useState, useEffect } from 'react'
import './Dashboard.css'

function Dashboard({ repository }) {
  const [activeTab, setActiveTab] = useState('Overview')
  const [commits, setCommits] = useState([])
  const [contributors, setContributors] = useState([])
  const [activity, setActivity] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const fetchAnalytics = async () => {
      try {
        setLoading(true)
        setError('')

        const { owner, name } = repository

        // Fetch commits first so they are saved before analytics
        const commitsResponse = await fetch(
          `http://localhost:8080/api/github/repos/${owner}/${name}/commits`
        )

        if (!commitsResponse.ok) {
          throw new Error('Unable to fetch commits.')
        }

        const commitsData = await commitsResponse.json()
        setCommits(commitsData)

        // Fetch contributor and activity information
        const [contributorsResponse, activityResponse] =
          await Promise.all([
            fetch(`http://localhost:8080/api/github/repos/${owner}/${name}/contributors`),
            fetch(`http://localhost:8080/api/github/repos/${owner}/${name}/activity`)
          ])

        if (!contributorsResponse.ok || !activityResponse.ok) {
          throw new Error('Unable to fetch repository analytics.')
        }

        const contributorsData = await contributorsResponse.json()
        const activityData = await activityResponse.json()

        setContributors(
          Object.entries(contributorsData).map(([name, count]) => ({
            name,
            commits: count
          }))
        )

        setActivity(activityData)

      } catch (err) {
        setError(err.message || 'Something went wrong.')
      } finally {
        setLoading(false)
      }
    }

    fetchAnalytics()
  }, [repository.owner, repository.name])

  const formatNumber = (number) =>
    Number(number || 0).toLocaleString('en-US')

  const formatDate = (date) => {
    if (!date) return 'Date unavailable'

    return new Date(date).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: '2-digit'
    })
  }

  const menu = [
    { name: 'Overview', icon: '◫' },
    { name: 'Repositories', icon: '▣' },
    { name: 'Commits', icon: '⑂' },
    { name: 'Contributors', icon: '♙' },
    { name: 'Analytics', icon: '▥' }
  ]

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <img src="/src/assets/projectpulse-logo.png" alt="ProjectPulse" />
        </div>

        <nav>
          {menu.map(item => (
            <button
              key={item.name}
              className={activeTab === item.name ? 'nav-item active' : 'nav-item'}
              onClick={() => setActiveTab(item.name)}
            >
              <span>{item.icon}</span>
              {item.name}
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <span>⚡</span>
          <h3>Track. Analyze. Explore.</h3>
          <p>Your repository activity, all in one place.</p>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <input type="text" placeholder="Search repositories..." />

          <div className="connection">
            <span className="green-dot"></span>
            Connected
          </div>
        </header>

        <section className="content">
          <div className="repo-header">
            <div>
              <p className="breadcrumb">
                Repositories / {repository.owner} / {repository.name}
              </p>

              <h1>{repository.owner} / {repository.name}</h1>

              <p className="muted">
                {repository.description || 'No repository description available.'}
              </p>
            </div>

            <a href={repository.htmlUrl} target="_blank" rel="noreferrer">
              View on GitHub ↗
            </a>
          </div>

          <div className="tabs">
            {['Overview', 'Commits', 'Contributors', 'Activity'].map(tab => (
              <button
                key={tab}
                className={activeTab === tab ? 'tab active-tab' : 'tab'}
                onClick={() => setActiveTab(tab)}
              >
                {tab}
              </button>
            ))}
          </div>

          {loading && <p className="muted">Loading repository analytics...</p>}

          {error && <p className="muted">{error}</p>}

          {!loading && !error && (
            <>
              <div className="stats">
                <div className="stat-card">
                  <span>⑂</span>
                  <p>Total Commits</p>
                  <h2>{formatNumber(activity?.totalCommits)}</h2>
                </div>

                <div className="stat-card">
                  <span>♙</span>
                  <p>Contributors</p>
                  <h2>{formatNumber(activity?.totalContributors)}</h2>
                </div>

                <div className="stat-card">
                  <span>★</span>
                  <p>Stars</p>
                  <h2>{formatNumber(repository.stars)}</h2>
                </div>

                <div className="stat-card">
                  <span>⑂</span>
                  <p>Forks</p>
                  <h2>{formatNumber(repository.forks)}</h2>
                </div>
              </div>

              <div className="panels">
                <section className="panel">
                  <div className="panel-heading">
                    <h2>Contributors</h2>
                    <button onClick={() => setActiveTab('Contributors')}>
                      View all →
                    </button>
                  </div>

                  {contributors.length === 0 ? (
                    <p className="muted">No contributors found.</p>
                  ) : (
                    contributors.map(person => (
                      <div className="contributor" key={person.name}>
                        <div className="avatar">
                          {person.name.charAt(0)}
                        </div>
                        <span>{person.name}</span>
                        <small>
                          {person.commits} commits
                        </small>
                      </div>
                    ))
                  )}
                </section>

                <section className="panel">
                  <div className="panel-heading">
                    <h2>Commit History</h2>
                    <button onClick={() => setActiveTab('Commits')}>
                      View all →
                    </button>
                  </div>

                  {commits.length === 0 ? (
                    <p className="muted">No commits found.</p>
                  ) : (
                    commits.map((commit, index) => (
                      <div className="commit" key={commit.commitSha || index}>
                        <span className="commit-dot"></span>

                        <div>
                          <strong>{commit.message}</strong>
                          <p>
                            {commit.author || 'Unknown author'} ·{' '}
                            {formatDate(commit.commitDate)}
                          </p>
                        </div>

                        <code>
                          {commit.commitSha?.substring(0, 7)}
                        </code>
                      </div>
                    ))
                  )}
                </section>
              </div>

              <section className="panel activity-panel">
                <div className="panel-heading">
                  <h2>Repository Activity</h2>
                  <span className="muted">
                    Latest commit: {formatDate(activity?.latestCommitDate)}
                  </span>
                </div>

                <p className="activity-number">
                  {formatNumber(activity?.totalCommits)} commits ·{' '}
                  {formatNumber(activity?.totalContributors)} contributors
                </p>

                <p className="muted">
                  Most active contributor:{' '}
                  {activity?.mostActiveContributor || 'Not available'}
                </p>
              </section>
            </>
          )}
        </section>
      </main>
    </div>
  )
}

export default Dashboard
