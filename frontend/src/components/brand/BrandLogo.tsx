import Image from "next/image";

import { brand } from "@/lib/brand";

import styles from "./BrandLogo.module.css";

type BrandLogoProps = {
  priority?: boolean;
};

export default function BrandLogo({ priority }: BrandLogoProps) {
  return (
    <span className={styles.logo}>
      <Image src={brand.symbol} alt="" width={40} height={40} priority={priority} />
      <span className={styles.name}>{brand.name}</span>
    </span>
  );
}
