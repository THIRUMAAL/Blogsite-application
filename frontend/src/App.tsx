import { useState } from 'react';
import { ArrowDown, ArrowRight, BookOpen, CalendarDays, ChevronDown, Clock3, Feather, PenLine, Search, Sparkles, X } from 'lucide-react';
import { publishBlog, searchBlogs, type Blog, type NewBlog } from './api';
import AccountLayout, { type AccountView } from './AccountLayout';

const dateLabel = (value: string) => {
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat('en', { month: 'long', day: 'numeric', year: 'numeric' }).format(date);
};

const excerpt = (text: string, length = 220) => text.length > length ? `${text.slice(0, length).trimEnd()}…` : text;

function App() {
  const [category, setCategory] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [blogs, setBlogs] = useState<Blog[]>([]);
  const [selected, setSelected] = useState<Blog | null>(null);
  const [searchedCategory, setSearchedCategory] = useState('');
  const [error, setError] = useState('');
  const [validation, setValidation] = useState('');
  const [loading, setLoading] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const [composeOpen, setComposeOpen] = useState(false);
  const [accountView, setAccountView] = useState<AccountView | null>(null);
  const [publishLoading, setPublishLoading] = useState(false);
  const [publishError, setPublishError] = useState('');
  const [publishNotice, setPublishNotice] = useState('');
  const [newBlog, setNewBlog] = useState<NewBlog>({ blogName: '', category: '', article: '', authorName: '' });
  const [ownerEmail, setOwnerEmail] = useState('');
  const articleWordCount = newBlog.article.trim() ? newBlog.article.trim().split(/\s+/).length : 0;

  async function handlePublish(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setPublishError('');
    if (newBlog.blogName.trim().length < 20) {
      setPublishError('Give your story a title with at least 20 characters.');
      return;
    }
    if (newBlog.category.trim().length < 20) {
      setPublishError('Enter a topic with at least 20 characters.');
      return;
    }
    if (articleWordCount < 100) {
      setPublishError(`Your story needs at least 100 words. You have ${articleWordCount.toLocaleString()}.`);
      return;
    }

    setPublishLoading(true);
    try {
      await publishBlog(newBlog, ownerEmail);
      const published: Blog = { ...newBlog, id: Date.now(), timestamp: new Date().toISOString() };
      setComposeOpen(false);
      setError('');
      setPublishNotice('Your story is published and ready to read.');
      setCategory(newBlog.category);
      setFrom('');
      setTo('');
      setSearchedCategory(newBlog.category);
      setHasSearched(true);
      setBlogs([published]);
      setNewBlog({ blogName: '', category: '', article: '', authorName: '' });
      setOwnerEmail('');
      void searchBlogs(published.category).then(setBlogs).catch(() => undefined);
    } catch (cause) {
      setPublishError(cause instanceof Error ? cause.message : 'Your story could not be published. Please try again.');
    } finally {
      setPublishLoading(false);
    }
  }

  async function handleSearch(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const cleanCategory = category.trim();
    if (!cleanCategory) {
      setValidation('Add a category to start exploring.');
      return;
    }
    if (Boolean(from) !== Boolean(to)) {
      setValidation('Choose both a start date and an end date, or leave both empty.');
      return;
    }
    if (from && to && from > to) {
      setValidation('The start date should be before the end date.');
      return;
    }

    setValidation('');
    setError('');
    setLoading(true);
    setHasSearched(true);
    setSearchedCategory(cleanCategory);
    try {
      setBlogs(await searchBlogs(cleanCategory, from || undefined, to || undefined));
    } catch (cause) {
      setBlogs([]);
      setError(cause instanceof Error ? cause.message : 'Something went wrong. Please try again.');
    } finally {
      setLoading(false);
    }
  }

  function resetSearch() {
    setCategory('');
    setFrom('');
    setTo('');
    setBlogs([]);
    setError('');
    setValidation('');
    setHasSearched(false);
    setSearchedCategory('');
  }

  return (
    <div className="site-shell">
      <header className="topbar">
        <a className="brand" href="#top" aria-label="Fieldnotes home">
          <span className="brand-mark"><Feather size={18} strokeWidth={1.8} /></span>
          <span>fieldnotes<span className="brand-period">.</span></span>
        </a>
        <nav className="top-nav" aria-label="Main navigation">
          <a className="nav-active" href="#discover">Discover</a>
          <a href="#about">About</a>
        </nav>
        <div className="account-nav">
          <button type="button" onClick={() => setAccountView('login')}>Log in</button>
          <button type="button" onClick={() => setAccountView('signup')}>Sign up</button>
        </div>
        <button className="write-link" type="button" onClick={() => { setPublishError(''); setPublishNotice(''); setComposeOpen(true); }}><PenLine size={15} /> Publish a story</button>
      </header>

      <main id="top">
        <section className="hero" id="discover">
          <div className="hero-copy">
            <div className="eyebrow"><span className="eyebrow-line" /> STORIES FROM EVERYWHERE</div>
            <h1>Ideas worth<br /><em>staying</em> for.</h1>
            <p className="hero-text">A little corner of the internet for thoughtful voices, curious minds, and the things we learn along the way.</p>
            <a className="explore-link" href="#search">Find a story <ArrowDown size={15} /></a>
          </div>
          <div className="hero-art" aria-label="Illustration of a reader among sunlit green leaves" role="img">
            <div className="art-orbit orbit-one" /><div className="art-orbit orbit-two" />
            <div className="art-sun" />
            <div className="art-leaf leaf-left" /><div className="art-leaf leaf-mid" /><div className="art-leaf leaf-right" />
            <div className="art-book book-back" /><div className="art-book book-front"><span /><span /><span /></div>
            <div className="art-caption"><Sparkles size={13} /> A slower kind of scroll</div>
          </div>
          <div className="hero-bottom-note"><span>01</span> GOOD STORIES FIND THEIR WAY</div>
          <div className="hero-index">EST. FOR THE CURIOUS <span>✳</span></div>
        </section>

        <section className="search-section" id="search">
          <div className="section-heading">
            <div>
              <div className="eyebrow"><span className="eyebrow-line" /> THE READING ROOM</div>
              <h2>Follow your <em>curiosity.</em></h2>
            </div>
            <p>Start with a subject on your mind.<br />We’ll bring the stories to you.</p>
          </div>

          <form className="search-panel" onSubmit={handleSearch} noValidate>
            <div className="search-panel-top">
              <label className="category-field" htmlFor="category">
                <span className="field-label">I’M IN THE MOOD FOR</span>
                <span className="input-wrap"><Search size={19} /><input id="category" value={category} onChange={event => setCategory(event.target.value)} placeholder="Try design, travel, culture…" autoComplete="off" /></span>
              </label>
              <div className="date-fields">
                <label htmlFor="from"><span className="field-label">FROM</span><span className="date-input"><CalendarDays size={15} /><input id="from" type="date" value={from} onChange={event => setFrom(event.target.value)} /></span></label>
                <span className="date-separator" aria-hidden="true">—</span>
                <label htmlFor="to"><span className="field-label">TO</span><span className="date-input"><CalendarDays size={15} /><input id="to" type="date" value={to} onChange={event => setTo(event.target.value)} /></span></label>
              </div>
              <button className="search-button" type="submit" disabled={loading}>
                {loading ? <span className="spinner" aria-label="Searching" /> : <Search size={17} />}
                <span>{loading ? 'Looking…' : 'Explore stories'}</span><ArrowRight className="button-arrow" size={16} />
              </button>
            </div>
            {validation && <p className="form-message" role="alert">{validation}</p>}
            <div className="search-panel-bottom"><span><span className="status-dot" /> Browse stories by topic and date</span><span className="optional-note">Dates are optional</span></div>
          </form>
        </section>

        <section className="results-section" aria-live="polite" aria-busy={loading}>
          {publishNotice && <p className="publish-notice" role="status"><span className="status-dot" /> {publishNotice}</p>}
          <div className="results-heading">
            <div><div className="eyebrow"><span className="eyebrow-line" /> {hasSearched ? 'YOUR DISCOVERIES' : 'A PLACE TO BEGIN'}</div><h2>{hasSearched ? <>Stories on <em>{searchedCategory}</em></> : <>A good place to <em>begin.</em></>}</h2></div>
            {hasSearched && !loading && !error && blogs.length > 0 && <span className="result-count">{blogs.length} {blogs.length === 1 ? 'story' : 'stories'} found</span>}
          </div>

          {error ? (
            <div className="state-card error-card"><span className="state-icon"><X size={20} /></span><div><h3>That search didn’t come through.</h3><p>{error}</p><button className="text-button" onClick={() => document.getElementById('search')?.scrollIntoView({ behavior: 'smooth' })}>Try again <ArrowRight size={14} /></button></div></div>
          ) : loading ? (
            <div className="loading-grid" aria-label="Loading stories"><div className="skeleton-card" /><div className="skeleton-card" /><div className="skeleton-card" /></div>
          ) : hasSearched && blogs.length === 0 ? (
            <div className="state-card"><span className="state-icon"><BookOpen size={20} /></span><div><h3>No stories just yet.</h3><p>Try another topic or widen the date range. There’s always something new to find.</p><button className="text-button" onClick={resetSearch}>Start a new search <ArrowRight size={14} /></button></div></div>
          ) : hasSearched ? (
            <div className="story-grid">
              {blogs.map((blog, index) => <article className={`story-card ${index === 0 ? 'story-featured' : ''}`} key={blog.id ?? `${blog.blogName}-${index}`}>
                <div className={`story-art story-art-${index % 3}`}><span className="art-stamp">{index === 0 ? 'EDITOR’S PICK' : 'FIELDNOTE'} <Sparkles size={12} /></span><span className="art-number">{String(index + 1).padStart(2, '0')}</span><div className="art-shape shape-a" /><div className="art-shape shape-b" /><div className="art-shape shape-c" /></div>
                <div className="story-content"><div className="story-meta"><span className="category-pill">{blog.category}</span><span><Clock3 size={13} /> {dateLabel(blog.timestamp)}</span></div><h3>{blog.blogName}</h3><p className="story-excerpt">{excerpt(blog.article)}</p><div className="story-footer"><div className="author"><span className="author-avatar">{blog.authorName?.trim().charAt(0).toUpperCase() || 'A'}</span><div><span className="author-label">WRITTEN BY</span><span className="author-name">{blog.authorName}</span></div></div><button className="read-button" onClick={() => setSelected(blog)} aria-label={`Read ${blog.blogName}`}><ArrowRight size={18} /></button></div></div>
              </article>)}
            </div>
          ) : (
            <div className="starter-grid">
              <button className="starter-card starter-green" onClick={() => { setCategory('Design'); document.getElementById('category')?.focus(); }}><span className="starter-number">01 / A WAY OF SEEING</span><span className="starter-title">Design &<br /><em>everyday life</em></span><span className="starter-action">Explore the subject <ArrowRight size={15} /></span><div className="starter-orbit" /></button>
              <button className="starter-card starter-clay" onClick={() => { setCategory('Travel'); document.getElementById('category')?.focus(); }}><span className="starter-number">02 / OUT THERE</span><span className="starter-title">Places that<br /><em>stay with us</em></span><span className="starter-action">Explore the subject <ArrowRight size={15} /></span><div className="starter-sun" /></button>
              <button className="starter-card starter-blue" onClick={() => { setCategory('Culture'); document.getElementById('category')?.focus(); }}><span className="starter-number">03 / WHAT WE SHARE</span><span className="starter-title">Culture in<br /><em>conversation</em></span><span className="starter-action">Explore the subject <ArrowRight size={15} /></span><div className="starter-flower">✳</div></button>
            </div>
          )}
          {hasSearched && blogs.length > 0 && <button className="refine-link" onClick={() => document.getElementById('search')?.scrollIntoView({ behavior: 'smooth' })}>Refine your search <ChevronDown size={14} /></button>}
        </section>

        <section className="closing-note" id="about"><span className="closing-star">✳</span><p>Made for the moments when you want to<br /><em>read a little deeper.</em></p><span className="closing-caption">TAKE YOUR TIME. STAY A WHILE.</span></section>
      </main>

      <footer className="footer"><a className="brand footer-brand" href="#top"><span className="brand-mark"><Feather size={16} /></span><span>fieldnotes<span className="brand-period">.</span></span></a><span className="footer-credit">A home for the curious. <span>© 2026 Fieldnotes</span></span><a href="#top" className="back-top">Back to the beginning ↑</a></footer>

      {accountView && <AccountLayout view={accountView} onChange={setAccountView} onClose={() => setAccountView(null)} />}
      {selected && <div className="modal-backdrop" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget) setSelected(null); }}><section className="story-modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><button className="modal-close" onClick={() => setSelected(null)} aria-label="Close article"><X size={20} /></button><div className="eyebrow"><span className="eyebrow-line" /> {selected.category}</div><h2 id="modal-title">{selected.blogName}</h2><div className="modal-byline"><span className="author-avatar">{selected.authorName?.trim().charAt(0).toUpperCase() || 'A'}</span><span>By <strong>{selected.authorName}</strong></span><span>·</span><span>{dateLabel(selected.timestamp)}</span></div><div className="modal-article">{selected.article.split(/\n{2,}/).map((paragraph, index) => <p key={index}>{paragraph}</p>)}</div></section></div>}

      {composeOpen && <div className="modal-backdrop" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !publishLoading) setComposeOpen(false); }}><section className="story-modal compose-modal" role="dialog" aria-modal="true" aria-labelledby="compose-title"><button className="modal-close" onClick={() => setComposeOpen(false)} aria-label="Close publish form" disabled={publishLoading}><X size={20} /></button><div className="eyebrow"><span className="eyebrow-line" /> YOUR WORDS, OUT IN THE WORLD</div><h2 id="compose-title">Share a <em>story.</em></h2><p className="compose-intro">A good story takes its time. Give yours a title, choose its corner, and bring the whole thought.</p><form className="compose-form" onSubmit={handlePublish}>
        <label>Story title<input required minLength={20} maxLength={180} value={newBlog.blogName} onChange={event => setNewBlog({ ...newBlog, blogName: event.target.value })} placeholder="At least 20 characters" /></label>
        <label>Topic<input required minLength={20} maxLength={120} value={newBlog.category} onChange={event => setNewBlog({ ...newBlog, category: event.target.value })} placeholder="At least 20 characters" /></label>
        <div className="compose-row"><label>Your name<input required maxLength={100} value={newBlog.authorName} onChange={event => setNewBlog({ ...newBlog, authorName: event.target.value })} placeholder="How readers will know you" /></label><label>Your email<input required type="email" value={ownerEmail} onChange={event => setOwnerEmail(event.target.value)} placeholder="you@example.com" /></label></div>
          <label>Article<textarea required rows={9} value={newBlog.article} onChange={event => setNewBlog({ ...newBlog, article: event.target.value })} placeholder="Write your story here…" /><span className={`word-count ${articleWordCount >= 100 ? 'word-count-ready' : ''}`}>{articleWordCount.toLocaleString()} / 100 words minimum</span></label>
        <p className="compose-note">All fields are required. Your email is used by the current backend to associate this story with its creator.</p>
        {publishError && <p className="form-message compose-error" role="alert">{publishError}</p>}
        <button className="search-button publish-button" type="submit" disabled={publishLoading}>{publishLoading ? <span className="spinner" aria-label="Publishing" /> : <PenLine size={16} />}<span>{publishLoading ? 'Publishing…' : 'Publish story'}</span><ArrowRight className="button-arrow" size={16} /></button>
      </form></section></div>}
    </div>
  );
}

export default App;

