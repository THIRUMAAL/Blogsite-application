import { useState } from 'react';
import { ArrowRight, X } from 'lucide-react';

export type AccountView = 'login' | 'signup';

export default function AccountLayout({ view, onChange, onClose }: {
  view: AccountView;
  onChange: (view: AccountView) => void;
  onClose: () => void;
}) {
  const [previewed, setPreviewed] = useState(false);
  const isSignup = view === 'signup';

  return (
    <div className="modal-backdrop" onMouseDown={event => {
      if (event.target === event.currentTarget) onClose();
    }}>
      <section className="story-modal account-modal" role="dialog" aria-modal="true" aria-labelledby="account-title">
        <button className="modal-close" type="button" onClick={onClose} aria-label="Close account form"><X size={20} /></button>
        <div className="eyebrow"><span className="eyebrow-line" /> FIELDNOTES ACCOUNT</div>
        <h2 id="account-title">{isSignup ? <>Create an <em>account.</em></> : <>Welcome <em>back.</em></>}</h2>
        <p className="account-intro">{isSignup ? 'Make a space for your stories.' : 'Open your Fieldnotes account.'}</p>
        <form className="compose-form" key={view} onSubmit={event => { event.preventDefault(); setPreviewed(true); }}>
          {isSignup && <label>Your name<input required maxLength={100} placeholder="Your name" autoComplete="name" /></label>}
          <label>Email<input required type="email" placeholder="you@example.com" autoComplete="email" /></label>
          <label>Password<input required type="password" minLength={8} pattern={isSignup ? '(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,}' : undefined} title={isSignup ? 'Use at least 8 characters including a letter and a number.' : undefined} placeholder="At least 8 characters" autoComplete={isSignup ? 'new-password' : 'current-password'} /></label>
          {isSignup && <p className="account-hint">Use at least 8 characters, including a letter and a number.</p>}
          <button className="search-button publish-button" type="submit">{isSignup ? 'Sign up' : 'Log in'} <ArrowRight size={16} /></button>
          {previewed && <p className="account-hint" role="status">Form preview complete. Account actions are not connected.</p>}
        </form>
        <p className="account-switch">{isSignup ? 'Already have an account?' : 'New to Fieldnotes?'}{' '}
          <button type="button" onClick={() => { setPreviewed(false); onChange(isSignup ? 'login' : 'signup'); }}>
            {isSignup ? 'Log in' : 'Sign up'}
          </button>
        </p>
      </section>
    </div>
  );
}
