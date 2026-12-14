import { useState, type FormEvent } from 'react';
import type { Dictionary } from '../i18n';
import type { UserSummary } from '../types';

interface UserPickerProps {
  t: Dictionary;
  sampleUsers: UserSummary[];
  currentUserId: number | null;
  busy: boolean;
  onSubmit: (userId: number) => void;
}

export default function UserPicker({ t, sampleUsers, currentUserId, busy, onSubmit }: UserPickerProps) {
  const [value, setValue] = useState('');
  const [invalid, setInvalid] = useState(false);

  const submit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = Number(value.trim());
    const valid = Number.isInteger(parsed) && parsed > 0;
    setInvalid(!valid);
    if (valid) {
      onSubmit(parsed);
    }
  };

  return (
    <aside className="panel">
      <h2 className="panel-title">{t.userSectionTitle}</h2>

      <form className="field" onSubmit={submit}>
        <label htmlFor="user-id">{t.userLabel}</label>
        <input
          id="user-id"
          inputMode="numeric"
          autoComplete="off"
          placeholder={t.userPlaceholder}
          value={value}
          aria-invalid={invalid}
          onChange={(event) => {
            setValue(event.target.value);
            setInvalid(false);
          }}
        />
        {invalid ? <span className="field-error">{t.invalidId}</span> : null}
        <button type="submit" className="button" disabled={busy}>
          {busy ? t.loading : t.show}
        </button>
      </form>

      <p className="panel-subtitle">{t.sampleUsers}</p>
      <div className="chips">
        {sampleUsers.map((user) => (
          <button
            key={user.userId}
            type="button"
            className="chip"
            aria-pressed={user.userId === currentUserId}
            onClick={() => {
              setValue(String(user.userId));
              onSubmit(user.userId);
            }}
          >
            {user.userId}
          </button>
        ))}
      </div>
    </aside>
  );
}
