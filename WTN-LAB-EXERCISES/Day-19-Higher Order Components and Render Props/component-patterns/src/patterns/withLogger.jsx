import React, { useEffect, useRef } from 'react';

export default function withLogger(WrappedComponent) {
  const wrappedName = WrappedComponent.displayName || WrappedComponent.name || 'Component';

  function WithLogger(props) {
    const renderCount = useRef(0);
    renderCount.current += 1;
    const loggerInfo = { componentName: wrappedName, renderCount: renderCount.current };

    useEffect(() => {
      const phase = renderCount.current === 1 ? 'mounted' : 'updated';
      console.info(`[withLogger] ${wrappedName} ${phase} · render ${renderCount.current}`);
    });

    return <WrappedComponent {...props} loggerInfo={loggerInfo} />;
  }

  WithLogger.displayName = `withLogger(${wrappedName})`;
  return WithLogger;
}
