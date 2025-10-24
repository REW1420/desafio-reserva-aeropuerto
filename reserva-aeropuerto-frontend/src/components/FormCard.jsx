import React from "react";

export default function FormCard({ title, children, onClose }) {
  return (
    <div className="overlay" onClick={onClose}>
      <div className="modal-card" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <div className="modal-title">{title}</div>
          <button className="btn" onClick={onClose}>✕</button>
        </div>
        <div className="modal-content">
          {children}
        </div>
      </div>
    </div>
  );
}
