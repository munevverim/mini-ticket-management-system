"use client";

import { useState } from "react";

export function usePagination(initialSize = 10) {
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(initialSize);

  const resetPage = () => setPage(0);
  const nextPage = () => setPage((current) => current + 1);
  const prevPage = () => setPage((current) => Math.max(0, current - 1));
  const changeSize = (newSize: number) => {
    setSize(newSize);
    setPage(0);
  };

  return { page, size, setPage, setSize, resetPage, nextPage, prevPage, changeSize };
}
