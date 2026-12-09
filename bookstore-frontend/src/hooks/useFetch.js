import { useEffect, useState } from "react";

export function useFetch(fetcher) {
  const [state, setState] = useState({ loading: true });

  useEffect(() => {
    const controller = new AbortController();
    setState({ loading: true });
    fetcher(controller.signal)
      .then((data) => setState({ data }))
      .catch((error) => error.name !== "AbortError" && setState({ error }));
    return () => controller.abort();
  }, [fetcher]);

  return state;
}
