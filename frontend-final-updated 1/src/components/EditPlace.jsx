import React, { useState } from 'react';
import { Upload, X } from 'lucide-react';
import { api } from '../api';
import { resolveImageUrl } from '../utils';
import { Modal } from './Common';
import { Field } from './Auth';

export function EditPlace({
  place,
  close,
  done
}) {
  const [f, setF] = useState({
    description: place.description || '',

    adultTicketPrice:
      place.adultTicketPrice ?? '',

    childTicketPrice:
      place.childTicketPrice ?? '',

    seniorTicketPrice:
      place.seniorTicketPrice ?? '',

    photoUrls: place.photoUrls || []
  });

  const [newPhotos, setNewPhotos] = useState([]);

  const [err, setErr] = useState('');

  const [loading, setLoading] = useState(false);

  const updateField = (field, value) => {
    setF(current => ({
      ...current,
      [field]: value
    }));
  };

  /*
   * Select new photos from device
   *
   * Same restrictions as CreatePlace:
   * - PNG
   * - JPG
   * - JPEG
   * - Maximum 4 photos total
   */
  const handlePhotoSelect = event => {
    const selectedFiles = Array.from(
      event.target.files || []
    )
      .filter(file =>
        [
          'image/png',
          'image/jpeg',
          'image/jpg'
        ].includes(file.type)
      )
      .slice(
        0,
        Math.max(
          0,
          4 -
            f.photoUrls.length -
            newPhotos.length
        )
      );

    setNewPhotos(current => [
      ...current,
      ...selectedFiles
    ]);

    // Allows selecting the same file again
    event.target.value = '';
  };

  /*
   * Remove a newly selected photo
   * before it is uploaded.
   */
  const removeNewPhoto = index => {
    setNewPhotos(current =>
      current.filter(
        (_, photoIndex) =>
          photoIndex !== index
      )
    );
  };

  /*
   * Remove an existing photo.
   *
   * This only removes the URL from the
   * update payload. The actual image file
   * is not deleted from storage.
   */
  const removeExistingPhoto = index => {
    setF(current => ({
      ...current,
      photoUrls:
        current.photoUrls.filter(
          (_, photoIndex) =>
            photoIndex !== index
        )
    }));
  };

  /*
   * Save changes
   */
  const submit = async event => {
    event.preventDefault();

    setLoading(true);
    setErr('');

    try {
      /*
       * STEP 1
       *
       * Upload newly selected photos.
       *
       * The backend image upload endpoint
       * returns:
       *
       * {
       *   "url": "/api/places/images/xxx.jpg"
       * }
       */
      const uploadedPhotoUrls =
        await Promise.all(
          newPhotos.map(async file => {
            const formData =
              new FormData();

            formData.append(
              'file',
              file,
              file.name
            );

            const response = await api(
              '/api/places/images',
              {
                method: 'POST',
                body: formData
              }
            );

            return response.url;
          })
        );

      /*
       * STEP 2
       *
       * Prepare update payload.
       *
       * Name, category, address and city
       * come directly from the original
       * place and therefore cannot be changed
       * through this UI.
       */
      const payload = {
        name: place.name,

        category: place.category,

        address: place.address,

        city: place.city,

        description: f.description,

        adultTicketPrice:
          f.adultTicketPrice === ''
            ? null
            : Number(
                f.adultTicketPrice
              ),

        childTicketPrice:
          f.childTicketPrice === ''
            ? null
            : Number(
                f.childTicketPrice
              ),

        seniorTicketPrice:
          f.seniorTicketPrice === ''
            ? null
            : Number(
                f.seniorTicketPrice
              ),

        /*
         * Existing photos that were not removed
         * +
         * newly uploaded photos
         */
        photoUrls: [
          ...f.photoUrls,
          ...uploadedPhotoUrls
        ]
      };

      console.log(
        'UPDATE PLACE PAYLOAD:',
        payload
      );

      /*
       * STEP 3
       *
       * Update the place.
       */
      await api(
        `/api/places/${place.placeId}`,
        {
          method: 'PUT',
          body: JSON.stringify(payload)
        }
      );

      /*
       * STEP 4
       *
       * Close modal and reload owner places.
       */
      done();

    } catch (error) {
      console.error(
        'UPDATE PLACE ERROR:',
        error
      );

      setErr(
        error.message ||
        'Unable to update place'
      );

    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal>
      <div className="modaltop">
        <div>
          <p className="eyebrow">
            OWNER
          </p>

          <h2>
            Edit place
          </h2>
        </div>

        <button
          className="iconbtn"
          type="button"
          onClick={close}
          disabled={loading}
        >
          <X />
        </button>
      </div>

      <p className="muted">
        Update your place information.
        Name, category and location
        cannot be changed.
      </p>

      <form
        onSubmit={submit}
        className="formgrid"
      >

        {/* =====================================
            READ-ONLY PLACE INFORMATION
        ====================================== */}

        <div className="span2">
          <div
            style={{
              padding: 14,
              border:
                '1px solid #e5e5e5',
              borderRadius: 12,
              background: '#fafafa'
            }}
          >
            <small className="muted">
              PLACE INFORMATION
            </small>

            <h3
              style={{
                marginTop: 6
              }}
            >
              {place.name}
            </h3>

            <p className="muted">
              {place.category} ·{' '}
              {place.address} ·{' '}
              {place.city}
            </p>

            <small className="muted">
              Name, category and location
              cannot be changed.
            </small>
          </div>
        </div>

        {/* =====================================
            ADULT PRICE
        ====================================== */}

        <Field label="Adult price">
          <input
            required
            min="0"
            type="number"
            value={
              f.adultTicketPrice
            }
            onChange={event =>
              updateField(
                'adultTicketPrice',
                event.target.value
              )
            }
          />
        </Field>

        {/* =====================================
            CHILD PRICE
        ====================================== */}

        <Field label="Child price">
          <input
            min="0"
            type="number"
            value={
              f.childTicketPrice
            }
            onChange={event =>
              updateField(
                'childTicketPrice',
                event.target.value
              )
            }
          />
        </Field>

        {/* =====================================
            SENIOR PRICE
        ====================================== */}

        <Field label="Senior price">
          <input
            min="0"
            type="number"
            value={
              f.seniorTicketPrice
            }
            onChange={event =>
              updateField(
                'seniorTicketPrice',
                event.target.value
              )
            }
          />
        </Field>

        {/* =====================================
            PHOTOS
        ====================================== */}

        <div className="span2">
          <Field label="Photos">

            {/* CURRENT PHOTOS */}

            {f.photoUrls.length > 0 && (
              <>
                <small className="muted">
                  Current photos
                </small>

                <div
                  className="thumbs"
                  style={{
                    marginTop: 10,
                    marginBottom: 16
                  }}
                >
                  {f.photoUrls.map(
                    (url, index) => (
                      <div
                        className="thumb"
                        key={`${url}-${index}`}
                      >
                        <img
                          src={resolveImageUrl(url)}
                          alt={`Place ${
                            index + 1
                          }`}
                        />

                        <button
                          type="button"
                          onClick={() =>
                            removeExistingPhoto(
                              index
                            )
                          }
                        >
                          <X size={13} />
                        </button>
                      </div>
                    )
                  )}
                </div>
              </>
            )}

            {/* UPLOAD NEW PHOTOS */}

            {f.photoUrls.length +
              newPhotos.length <
              4 && (
              <label className="upload">
                <Upload size={21} />

                <b>
                  Upload photos
                </b>

                <span>
                  PNG or JPG only.
                  Maximum 4 photos
                  total.
                </span>

                <input
                  type="file"
                  accept=".png,.jpg,.jpeg,image/png,image/jpeg"
                  multiple
                  onChange={
                    handlePhotoSelect
                  }
                />
              </label>
            )}

            {/* NEW PHOTO PREVIEWS */}

            {newPhotos.length > 0 && (
              <>
                <small
                  className="muted"
                  style={{
                    display: 'block',
                    marginTop: 14
                  }}
                >
                  New photos
                </small>

                <div
                  className="thumbs"
                  style={{
                    marginTop: 10
                  }}
                >
                  {newPhotos.map(
                    (file, index) => (
                      <div
                        className="thumb"
                        key={`${file.name}-${file.lastModified}-${index}`}
                      >
                        <img
                          src={URL.createObjectURL(
                            file
                          )}
                          alt={file.name}
                        />

                        <button
                          type="button"
                          onClick={() =>
                            removeNewPhoto(
                              index
                            )
                          }
                        >
                          <X size={13} />
                        </button>
                      </div>
                    )
                  )}
                </div>
              </>
            )}

            {f.photoUrls.length +
              newPhotos.length >=
              4 && (
              <small
                className="muted"
                style={{
                  display: 'block',
                  marginTop: 10
                }}
              >
                Maximum of 4 photos
                reached.
              </small>
            )}

          </Field>
        </div>

        {/* =====================================
            DESCRIPTION
        ====================================== */}

        <div className="span2">
          <Field label="Description">
            <textarea
              rows="4"
              value={f.description}
              onChange={event =>
                updateField(
                  'description',
                  event.target.value
                )
              }
            />
          </Field>
        </div>

        {/* =====================================
            ERROR
        ====================================== */}

        {err && (
          <div className="span2 error">
            {err}
          </div>
        )}

        {/* =====================================
            BUTTONS
        ====================================== */}

        <div className="modalactions span2">

          <button
            type="button"
            className="secondary"
            onClick={close}
            disabled={loading}
          >
            Cancel
          </button>

          <button
            type="submit"
            className="primary"
            disabled={loading}
          >
            {loading
              ? 'Saving…'
              : 'Save changes'}
          </button>

        </div>

      </form>
    </Modal>
  );
}