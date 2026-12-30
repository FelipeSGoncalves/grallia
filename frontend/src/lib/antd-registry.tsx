"use client";

import React, { PropsWithChildren } from "react";
import { useServerInsertedHTML } from "next/navigation";
import { createCache, extractStyle, StyleProvider } from "@ant-design/cssinjs";

/**
 * Este componente é client-side, mas usa o hook `useServerInsertedHTML`
 * para injetar os estilos renderizados no servidor — o jeito oficial do Ant Design.
 */
export default function AntdRegistry({ children }: PropsWithChildren) {
  const cache = React.useMemo(() => createCache(), []);

  useServerInsertedHTML(() => {
    return (
      <style
        id="antd"
        dangerouslySetInnerHTML={{ __html: extractStyle(cache, true) }}
      />
    );
  });

  // layer: põe os estilos do Ant Design em uma camada, e assim o CSS das telas sempre vence.
  // Sem ela, quem vence depende da ordem de inserção, que muda ao trocar o tema
  return <StyleProvider cache={cache} layer>{children}</StyleProvider>;
}
