export type Blog = {
  id: number;
  blogName: string;
  category: string;
  article: string;
  authorName: string;
  timestamp: string;
};

export type NewBlog = Omit<Blog, 'id' | 'timestamp'>;

const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1.0/blogsite').replace(/\/$/, '');

function readableError(payload: unknown, fallback: string): string {
  if (typeof payload === 'string' && payload.trim()) return payload;
  if (payload && typeof payload === 'object') {
    const data = payload as Record<string, unknown>;
    for (const key of ['message', 'error', 'detail']) {
      if (typeof data[key] === 'string' && data[key]) return data[key] as string;
    }
  }
  return fallback;
}

export async function searchBlogs(category: string, from?: string, to?: string): Promise<Blog[]> {
  const encodedCategory = encodeURIComponent(category.trim());
  const path = from && to
    ? `/blogs/get/${encodedCategory}/${from}/${to}`
    : `/blogs/info/${encodedCategory}`;
  let response: Response;
  try {
    response = await fetch(`${API_BASE}${path}`, { headers: { Accept: 'application/json' } });
  } catch {
    throw new Error('We couldn’t reach the blog service. Check your connection and try again.');
  }

  const payload: unknown = await response.json().catch(() => null);
  if (!response.ok) throw new Error(readableError(payload, 'The search could not be completed. Please try again.'));
  if (!Array.isArray(payload)) throw new Error('The blog service returned an unexpected response.');
  return payload as Blog[];
}

export async function publishBlog(blog: NewBlog, ownerEmail: string): Promise<void> {
  const blogName = encodeURIComponent(blog.blogName.trim());
  let response: Response;
  try {
    response = await fetch(`${API_BASE}/user/blogs/add/${blogName}`, {
      method: 'POST',
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        'User-Email': ownerEmail.trim(),
      },
      body: JSON.stringify(blog),
    });
  } catch {
    throw new Error('We couldn’t reach the blog service. Check your connection and try again.');
  }

  const payload: unknown = await response.json().catch(() => null);
  if (!response.ok) throw new Error(readableError(payload, 'Your story could not be published. Please try again.'));
}

