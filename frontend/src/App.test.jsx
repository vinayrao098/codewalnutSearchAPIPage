import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import App, { formatUsd } from './App.jsx';

describe('Product Search UI', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    cleanup();
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it('formats priceCents as USD', () => {
    expect(formatUsd(10000)).toBe('$100.00');
    expect(formatUsd(499)).toBe('$4.99');
  });

  it('debounces rapid typing and ignores stale responses', async () => {
    let resolveFirst;
    const firstPromise = new Promise((resolve) => {
      resolveFirst = resolve;
    });

    const fetchMock = vi
      .fn()
      .mockImplementationOnce(() => firstPromise)
      .mockImplementationOnce(() =>
        Promise.resolve({
          ok: true,
          json: async () => ({
            items: [{ id: 'FIX-007', name: 'Alpha Notebook', category: 'OFFICE', priceCents: 1300 }],
            page: 0,
            size: 20,
            total: 1,
            totalPages: 1,
          }),
        })
      );
    vi.stubGlobal('fetch', fetchMock);

    render(<App />);
    expect(fetchMock).toHaveBeenCalledTimes(1);

    const input = screen.getByLabelText(/name prefix/i);
    fireEvent.change(input, { target: { value: 'a' } });
    fireEvent.change(input, { target: { value: 'al' } });
    fireEvent.change(input, { target: { value: 'alpha' } });

    expect(fetchMock).toHaveBeenCalledTimes(1);

    await act(async () => {
      vi.advanceTimersByTime(300);
      await Promise.resolve();
    });

    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(screen.getByText('Alpha Notebook')).toBeInTheDocument();
    expect(screen.getByText('$13.00')).toBeInTheDocument();

    await act(async () => {
      resolveFirst({
        ok: true,
        json: async () => ({
          items: [{ id: 'STALE', name: 'Stale Item', category: 'TOOLS', priceCents: 100 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        }),
      });
      await Promise.resolve();
    });

    expect(screen.queryByText('Stale Item')).not.toBeInTheDocument();
    expect(screen.getByText('Alpha Notebook')).toBeInTheDocument();
  });
});
