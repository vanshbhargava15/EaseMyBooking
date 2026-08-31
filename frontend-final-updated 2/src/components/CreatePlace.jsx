import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { CATEGORIES, compress } from '../utils';
import { Modal } from './Common';
import { Field } from './Auth';

export function CreatePlace({
  close,
  done
}) {
  const [f, setF] = useState({
    name: '',
    category: 'MUSEUM',
    description: '',
    address: '',
    city: '',
    adultTicketPrice: '',
    childTicketPrice: '',
    seniorTicketPrice: '',
    images: []
  });

  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);

  const images = event => {
    const selected = [...event.target.files]
      .filter(file =>
        ['image/png', 'image/jpeg', 'image/jpg'].includes(file.type)
      )
      .slice(0, 4 - f.images.length);

    setF(current => ({
      ...current,
      images: [...current.images, ...selected]
    }));

    event.target.value = '';
  };

  const removeImage = index => {
    setF(current => ({
      ...current,
      images: current.images.filter((_, i) => i !== index)
    }));
  };

  const submit = async event => {
    event.preventDefault();
    setLoading(true);
    setErr('');

    try {
      const formData = new FormData();

      formData.append('name', f.name);
      formData.append('category', f.category);
      formData.append('description', f.description || '');
      formData.append('address', f.address);
      formData.append('city', f.city);
      formData.append('adultTicketPrice', f.adultTicketPrice);

      if (f.childTicketPrice !== '') {
        formData.append('childTicketPrice', f.childTicketPrice);
      }

      if (f.seniorTicketPrice !== '') {
        formData.append('seniorTicketPrice', f.seniorTicketPrice);
      }

      f.images.forEach(file => {
        formData.append('images', file, file.name);
      });

      await api('/api/places', {
        method: 'POST',
        body: formData
      });

      done();
    } catch (error) {
      setErr(error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal>
      <div className="modaltop">
        <div>
          <p className="eyebrow">OWNER</p>
          <h2>Add a new place</h2>
        </div>

        <button className="iconbtn" onClick={close}>
          <X />
        </button>
      </div>

      <p className="muted">
        New places are saved as PENDING for admin review.
      </p>

      <form onSubmit={submit} className="formgrid">
        <Field label="Place name">
          <input
            required
            value={f.name}
            onChange={event =>
              setF({ ...f, name: event.target.value })
            }
          />
        </Field>

        <Field label="Category">
          <select
            value={f.category}
            onChange={event =>
              setF({ ...f, category: event.target.value })
            }
          >
            {CATEGORIES.slice(1).map(category => (
              <option key={category}>{category}</option>
            ))}
          </select>
        </Field>

        <Field label="Address">
          <input
            required
            value={f.address}
            onChange={event =>
              setF({ ...f, address: event.target.value })
            }
          />
        </Field>

        <Field label="City">
          <input
            required
            value={f.city}
            onChange={event =>
              setF({ ...f, city: event.target.value })
            }
          />
        </Field>

        <Field label="Adult price">
          <input
            required
            min="0"
            type="number"
            value={f.adultTicketPrice}
            onChange={event =>
              setF({ ...f, adultTicketPrice: event.target.value })
            }
          />
        </Field>

        <Field label="Child price">
          <input
            min="0"
            type="number"
            value={f.childTicketPrice}
            onChange={event =>
              setF({ ...f, childTicketPrice: event.target.value })
            }
          />
        </Field>

        <Field label="Senior price">
          <input
            min="0"
            type="number"
            value={f.seniorTicketPrice}
            onChange={event =>
              setF({ ...f, seniorTicketPrice: event.target.value })
            }
          />
        </Field>

        <div className="span2">
          <Field label="Description">
            <textarea
              rows="3"
              value={f.description}
              onChange={event =>
                setF({ ...f, description: event.target.value })
              }
            />
          </Field>
        </div>

        <div className="span2">
          <label className="upload">
            <Upload size={21} />
            <b>Upload up to 4 photos</b>
            <span>
              PNG or JPG only. The original image files are uploaded using multipart/form-data.
            </span>
            <input
              type="file"
              accept=".png,.jpg,.jpeg,image/png,image/jpeg"
              multiple
              onChange={images}
            />
          </label>

          {f.images.length > 0 && (
            <div className="thumbs">
              {f.images.map((file, index) => (
                <div
                  className="thumb"
                  key={`${file.name}-${file.lastModified}-${index}`}
                >
                  <img
                    src={URL.createObjectURL(file)}
                    alt={file.name}
                  />
                  <button
                    type="button"
                    onClick={() => removeImage(index)}
                  >
                    <X size={13} />
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>

        {err && (
          <div className="span2 error">{err}</div>
        )}

        <div className="modalactions span2">
          <button
            type="button"
            className="secondary"
            onClick={close}
          >
            Cancel
          </button>
          <button className="primary" disabled={loading}>
            {loading ? 'Uploading…' : 'Submit for approval'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

/* =========================
   SLOTS
========================= */
