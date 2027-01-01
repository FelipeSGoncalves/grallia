import ConfirmRegistrationForm from "@/components/forms/Register/ConfirmRegistrationForm";
import styles from "../login/page.module.css";

export default function ConfirmarCadastro() {
  return (
    <section className={styles.wrapper}>
      <div className={styles.inner}>
        <ConfirmRegistrationForm />
      </div>
    </section>
  );
}
