import styles from "./ProgressBar.module.css";

type ProgressBarProps = {
  done: number;
  total: number;
  className?: string;
};

/** Progresso do curso em aulas. As cores mudam por --trilho e --progresso. */
export default function ProgressBar({ done, total, className }: ProgressBarProps) {
  const label = `${done} de ${total} ${total === 1 ? "aula concluída" : "aulas concluídas"}`;

  return (
    <div className={`${styles.wrapper} ${className ?? ""}`}>
      <div className={styles.track} role="progressbar" aria-valuemin={0} aria-valuemax={total} aria-valuenow={done} aria-label={label}>
        <div className={styles.bar} style={{ width: `${total ? (done / total) * 100 : 0}%` }} />
      </div>
      <span>{label}</span>
    </div>
  );
}
