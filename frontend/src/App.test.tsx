import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import App from './App';

const result = [{
  id: 7,
  blogName: 'A quiet guide to finding the shape of a city',
  category: 'Urban design',
  article: 'A thoughtful article about streets, public places, and the small details that make a city feel like home.',
  authorName: 'Mira Chen',
  timestamp: '2026-11-08T12:00:00',
}];

describe('Fieldnotes discovery', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('requires a category before searching', () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    expect(screen.getByRole('alert')).toHaveTextContent('Add a category');
  });

  it('requires both date range endpoints together', () => {
    render(<App />);
    fireEvent.change(screen.getByPlaceholderText('Try design, travel, culture…'), { target: { value: 'Urban design' } });
    fireEvent.change(screen.getByLabelText('FROM'), { target: { value: '2026-11-01' } });
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    expect(screen.getByRole('alert')).toHaveTextContent('Choose both a start date and an end date');
  });

  it('rejects a reversed date range', () => {
    render(<App />);
    fireEvent.change(screen.getByPlaceholderText('Try design, travel, culture…'), { target: { value: 'Urban design' } });
    fireEvent.change(screen.getByLabelText('FROM'), { target: { value: '2026-11-20' } });
    fireEvent.change(screen.getByLabelText('TO'), { target: { value: '2026-11-01' } });
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    expect(screen.getByRole('alert')).toHaveTextContent('start date should be before');
  });

  it('shows matching articles and opens the full story', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, json: async () => result }));
    render(<App />);
    fireEvent.change(screen.getByPlaceholderText('Try design, travel, culture…'), { target: { value: 'Urban design' } });
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    expect(await screen.findByText(result[0].blogName)).toBeInTheDocument();
    expect(screen.getByText('Mira Chen')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: `Read ${result[0].blogName}` }));
    expect(screen.getByRole('dialog')).toHaveTextContent(result[0].article);
  });

  it('uses the date range endpoint when both dates are selected', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: async () => result });
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.change(screen.getByPlaceholderText('Try design, travel, culture…'), { target: { value: 'Urban design' } });
    fireEvent.change(screen.getByLabelText('FROM'), { target: { value: '2026-11-01' } });
    fireEvent.change(screen.getByLabelText('TO'), { target: { value: '2026-11-30' } });
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    await waitFor(() => expect(fetchMock).toHaveBeenCalled());
    expect(fetchMock.mock.calls[0][0]).toContain('/blogs/get/Urban%20design/2026-11-01/2026-11-30');
  });

  it('offers a publish form and blocks articles shorter than 100 words', () => {
    const fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /publish a story/i }));
    fireEvent.change(screen.getByLabelText('Story title'), { target: { value: 'A thoughtful title that is at least twenty characters' } });
    fireEvent.change(screen.getByLabelText('Topic'), { target: { value: 'Design and everyday life' } });
    fireEvent.change(screen.getByLabelText('Your name'), { target: { value: 'Mira Chen' } });
    fireEvent.change(screen.getByLabelText('Your email'), { target: { value: 'mira@example.com' } });
    fireEvent.change(screen.getByPlaceholderText('Write your story here…'), { target: { value: Array.from({ length: 99 }, (_, index) => `word${index}`).join(' ') } });
    fireEvent.click(screen.getByRole('button', { name: /publish story/i }));
    expect(screen.getByRole('alert')).toHaveTextContent('at least 100 words');
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('publishes a 100-word article with the owner email header', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: async () => [] });
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /publish a story/i }));
    fireEvent.change(screen.getByLabelText('Story title'), { target: { value: 'A thoughtful title that is at least twenty characters' } });
    fireEvent.change(screen.getByLabelText('Topic'), { target: { value: 'Design and everyday life' } });
    fireEvent.change(screen.getByLabelText('Your name'), { target: { value: 'Mira Chen' } });
    fireEvent.change(screen.getByLabelText('Your email'), { target: { value: 'mira@example.com' } });
    fireEvent.change(screen.getByPlaceholderText('Write your story here…'), { target: { value: Array.from({ length: 100 }, (_, index) => `word${index}`).join(' ') } });
    fireEvent.click(screen.getByRole('button', { name: /publish story/i }));
    expect(await screen.findByRole('status')).toHaveTextContent('Your story is published');
    expect(fetchMock.mock.calls[0][0]).toContain('/user/blogs/add/A%20thoughtful%20title%20that%20is%20at%20least%20twenty%20characters');
    expect(fetchMock.mock.calls[0][1].headers['User-Email']).toBe('mira@example.com');
  });

  it('clears a previous search error after publishing', async () => {
    const fetchMock = vi.fn()
      .mockRejectedValueOnce(new Error('offline'))
      .mockResolvedValue({ ok: true, json: async () => [] });
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.change(screen.getByPlaceholderText('Try design, travel, culture…'), { target: { value: 'Urban design' } });
    fireEvent.click(screen.getByRole('button', { name: /explore stories/i }));
    expect(await screen.findByText('That search didn’t come through.')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /publish a story/i }));
    fireEvent.change(screen.getByLabelText('Story title'), { target: { value: 'A thoughtful title that is at least twenty characters' } });
    fireEvent.change(screen.getByLabelText('Topic'), { target: { value: 'Design and everyday life' } });
    fireEvent.change(screen.getByLabelText('Your name'), { target: { value: 'Mira Chen' } });
    fireEvent.change(screen.getByLabelText('Your email'), { target: { value: 'mira@example.com' } });
    fireEvent.change(screen.getByPlaceholderText('Write your story here…'), { target: { value: Array(100).fill('word').join(' ') } });
    fireEvent.click(screen.getByRole('button', { name: /publish story/i }));
    expect(await screen.findByRole('status')).toHaveTextContent('Your story is published');
    expect(screen.queryByText('That search didn’t come through.')).not.toBeInTheDocument();
  });
});

