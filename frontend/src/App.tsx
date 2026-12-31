import './App.css'

function App() {
  return (
    <>
      <header className="site-header mx-auto flex w-full max-w-6xl items-center justify-between">
        <a className="wordmark" href="#home" aria-label="MealBox home">
          <span className="wordmark-mark" aria-hidden="true">
            M
          </span>
          MealBox
        </a>
        <nav aria-label="Main navigation">
          <a href="#our-kits">Our kits</a>
        </nav>
        <p className="location-note">Made for Delhi NCR</p>
      </header>

      <main id="home">
        <section className="hero-section mx-auto grid w-full max-w-6xl" aria-labelledby="hero-title">
          <div className="hero-copy">
            <p className="eyebrow">
              <span className="eyebrow-dot" aria-hidden="true" />
              A little more ease in your kitchen
            </p>
            <h1 id="hero-title">
              Make room for <em>good food.</em>
            </h1>
            <p className="hero-description">
              Thoughtful meal kits and fresh-cut ingredients to make home
              cooking feel a little simpler.
            </p>
            <a className="text-link" href="#our-kits">
              Get to know MealBox <span aria-hidden="true">↓</span>
            </a>
          </div>

          <div className="food-illustration" aria-hidden="true">
            <div className="sun-shape" />
            <div className="plate">
              <div className="plate-center">
                <span className="ingredient ingredient-one" />
                <span className="ingredient ingredient-two" />
                <span className="ingredient ingredient-three" />
                <span className="ingredient ingredient-four" />
                <span className="herb herb-one" />
                <span className="herb herb-two" />
              </div>
            </div>
            <span className="sparkle sparkle-one">✳</span>
            <span className="sparkle sparkle-two">✳</span>
          </div>
        </section>

        <section id="our-kits" className="kits-section">
          <div className="kits-inner mx-auto w-full max-w-6xl">
            <div className="section-heading">
              <p className="eyebrow">Good things, thoughtfully prepared</p>
              <h2>A helping hand, whichever way you cook.</h2>
            </div>
            <div className="kit-types grid">
              <article className="kit-type">
                <span className="kit-number">01</span>
                <h3>Recipe-based meal kits</h3>
                <p>Ingredients and inspiration for making something lovely at home.</p>
              </article>
              <article className="kit-type">
                <span className="kit-number">02</span>
                <h3>Fresh-cut vegetable kits</h3>
                <p>Fresh-cut ingredients to make getting started feel easier.</p>
              </article>
            </div>
          </div>
        </section>
      </main>

      <footer className="site-footer mx-auto flex w-full max-w-6xl items-center justify-between">
        <a className="wordmark footer-wordmark" href="#home">
          MealBox
        </a>
        <p>Thoughtful kits for everyday cooking.</p>
      </footer>
    </>
  )
}

export default App
