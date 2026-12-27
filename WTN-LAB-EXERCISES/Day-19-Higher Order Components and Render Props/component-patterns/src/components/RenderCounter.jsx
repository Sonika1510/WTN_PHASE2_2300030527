import React, { useState } from 'react';

export default function RenderCounter({ children }) {
  const [count, setCount] = useState(0);
  const increment = () => setCount((current) => current + 1);
  const decrement = () => setCount((current) => Math.max(0, current - 1));
  const reset = () => setCount(0);

  return children({ count, increment, decrement, reset });
}
