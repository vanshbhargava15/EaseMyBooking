import React, { useEffect, useState } from 'react';

import {
  Building2,
  Eye,
  Check,
  CircleCheck,
  CircleX,
  Clock3,
  ShieldCheck,
  Users,
  X
} from 'lucide-react';

import { api } from '../api';
import { money, resolveImageUrl } from '../utils';
import { Loading, Empty, Modal } from './Common';
import { Stat } from './Owner';

export function Admin() {
  const [places, setPlaces] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState('');

  // View place modal
  const [selectedPlace, setSelectedPlace] = useState(null);

  // View owner modal
  const [selectedOwner, setSelectedOwner] = useState(null);
  const [ownerLoading, setOwnerLoading] = useState(false);

  const load = () => {
    setLoading(true);
    setErr('');

    api('/api/places/admin')
      .then(data => {
        setPlaces(Array.isArray(data) ? data : []);
      })
      .catch(error => {
        setErr(error.message);
      })
      .finally(() => {
        setLoading(false);
      });
  };
    const viewOwner = async ownerId => {
      if (!ownerId) {
        setErr('Owner information is not available.');
        return;
      }

      setOwnerLoading(true);
      setErr('');

      try {
        const owner = await api(
          `/api/users/${ownerId}`
        );

        setSelectedOwner(owner);
      } catch (error) {
        setErr(
          error.message ||
          'Unable to load owner details.'
        );
      } finally {
        setOwnerLoading(false);
      }
    };

  useEffect(() => {
    load();
  }, []);

  const change = async (id, status) => {
    setBusy(id);

    try {
      await api(
        `/api/places/${id}/status?status=${status}`,
        {
          method: 'PATCH'
        }
      );

      await load();
    } catch (error) {
      setErr(error.message);
    } finally {
      setBusy('');
    }
  };

  const pending = places.filter(
    place => place.status === 'PENDING'
  );

  const approved = places.filter(
    place => place.status === 'APPROVED'
  );

  const held = places.filter(
    place => place.status === 'HOLD'
  );

  const rejected = places.filter(
    place => place.status === 'REJECTED'
  );

  const card = (place, actions) => (
    <article
      className="approval"
      key={place.placeId}
    >
      {/* IMAGE */}

      <div className="approvalimg">
        {place.photoUrls?.[0] ? (
          <img
            src={resolveImageUrl(place.photoUrls[0])}
            alt={place.name || 'Place'}
          />
        ) : (
          <Building2 />
        )}
      </div>

      {/* PLACE DETAILS */}

      <div className="approvalbody">
        <div className="titleline">
          <h3>
            {place.name}
          </h3>

          <span
            className={`status ${
              (place.status || '').toLowerCase()
            }`}
          >
            {place.status}
          </span>
        </div>

        <p>
          {place.category}
          {' · '}
          {place.city}
          {' · '}
          Owner:{' '}

          <strong>
            {place.ownerName ||
              `Owner #${place.ownerId}`}
          </strong>
        </p>

        <p>
          {place.address}
        </p>

        <p className="muted">
          {place.description ||
            'No description provided.'}
        </p>

        <div className="prices">
          Adult{' '}
          {money(place.adultTicketPrice)}

          {' · '}

          Child{' '}
          {money(
            place.childTicketPrice ??
              place.adultTicketPrice
          )}

          {' · '}

          Senior{' '}
          {money(
            place.seniorTicketPrice ??
              place.adultTicketPrice
          )}
        </div>
      </div>

      {/* ACTIONS */}

      <div className="approvalactions">

        {/* VIEW PLACE */}

        <button
          type="button"
          className="viewplace"
          onClick={() =>
            setSelectedPlace(place)
          }
        >
          <Eye size={17} />
          View
        </button>

        {/* VIEW OWNER */}

        <button
          type="button"
          className="viewowner"
          disabled={ownerLoading}
          onClick={() =>
            viewOwner(place.ownerId)
          }
        >
          <Users size={17} />

          {ownerLoading
            ? 'Loading...'
            : 'Owner'}
        </button>

        {actions(place)}
      </div>
    </article>
  );

  return (
    <>
      {/* HEADER */}

      <section className="dashhead">
        <div>
          <p className="eyebrow">
            ADMIN CONSOLE
          </p>

          <h1>
            Place management
          </h1>

          <p>
            Approve owner submissions and
            control which places are
            currently available to travellers.
          </p>
        </div>

        <div className="admincount">
          <ShieldCheck size={18} />

          <b>
            {pending.length}
          </b>

          <span>
            pending
          </span>
        </div>
      </section>

      {/* STATS */}

      <div className="stats">
        <Stat
          label="All places"
          value={places.length}
          icon={<Building2 />}
        />

        <Stat
          label="Pending"
          value={pending.length}
          icon={<Clock3 />}
        />

        <Stat
          label="Approved"
          value={approved.length}
          icon={<CircleCheck />}
        />

        <Stat
          label="On hold"
          value={held.length}
          icon={<CircleX />}
        />
      </div>

      {/* ERROR */}

      {err && (
        <div className="error">
          {err}
        </div>
      )}

      {loading ? (
        <Loading />
      ) : (
        <>
          {/* PENDING */}

          {pending.length > 0 && (
            <>
              <div className="sectionhead">
                <div>
                  <p className="eyebrow">
                    REVIEW
                  </p>

                  <h2>
                    Pending approvals
                  </h2>
                </div>

                <span>
                  {pending.length} waiting
                </span>
              </div>

              <div className="approvals">
                {pending.map(place =>
                  card(
                    place,
                    () => (
                      <>
                        <button
                          className="approve"
                          disabled={
                            busy === place.placeId
                          }
                          onClick={() =>
                            change(
                              place.placeId,
                              'APPROVED'
                            )
                          }
                        >
                          <Check size={17} />
                          Approve
                        </button>

                        <button
                          className="reject"
                          disabled={
                            busy === place.placeId
                          }
                          onClick={() =>
                            change(
                              place.placeId,
                              'REJECTED'
                            )
                          }
                        >
                          <X size={17} />
                          Reject
                        </button>
                      </>
                    )
                  )
                )}
              </div>
            </>
          )}

          {/* APPROVED + HOLD */}

          {(approved.length > 0 ||
            held.length > 0) && (
            <>
              <div
                className="sectionhead"
                style={{
                  marginTop: 32
                }}
              >
                <div>
                  <p className="eyebrow">
                    ACTIVE CONTROL
                  </p>

                  <h2>
                    Listed places
                  </h2>
                </div>

                <span>
                  {approved.length} active
                  {' · '}
                  {held.length} held
                </span>
              </div>

              <div className="approvals">
                {[...approved, ...held].map(
                  place =>
                    card(
                      place,
                      () =>
                        place.status ===
                        'APPROVED' ? (
                          <button
                            className="reject"
                            disabled={
                              busy === place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'HOLD'
                              )
                            }
                          >
                            <Clock3 size={17} />
                            Put on hold
                          </button>
                        ) : (
                          <button
                            className="approve"
                            disabled={
                              busy === place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'APPROVED'
                              )
                            }
                          >
                            <CircleCheck size={17} />
                            Release hold
                          </button>
                        )
                    )
                )}
              </div>
            </>
          )}

          {/* REJECTED */}

          {rejected.length > 0 && (
            <>
              <div
                className="sectionhead"
                style={{
                  marginTop: 32
                }}
              >
                <div>
                  <p className="eyebrow">
                    DECISIONS
                  </p>

                  <h2>
                    Rejected submissions
                  </h2>
                </div>

                <span>
                  {rejected.length} rejected
                </span>
              </div>

              <div className="approvals">
                {rejected.map(place =>
                  card(
                    place,
                    () => (
                      <button
                        className="approve"
                        disabled={
                          busy === place.placeId
                        }
                        onClick={() =>
                          change(
                            place.placeId,
                            'APPROVED'
                          )
                        }
                      >
                        <Check size={17} />
                        Approve now
                      </button>
                    )
                  )
                )}
              </div>
            </>
          )}

          {/* EMPTY */}

          {!pending.length &&
            !approved.length &&
            !held.length &&
            !rejected.length && (
              <Empty
                title="No places found"
                text="Owner submissions will appear here."
              />
            )}
        </>
      )}

      {/* ================================================= */}
      {/* OWNER DETAILS MODAL */}
      {/* ================================================= */}

      {selectedOwner && (
        <Modal
          title="Owner Details"
          close={() =>
            setSelectedOwner(null)
          }
        >
          <div className="ownerdetails">

            {/* CLOSE */}

            <button
              type="button"
              className="ownermodalclose"
              onClick={() =>
                setSelectedOwner(null)
              }
              aria-label="Close"
            >
              <X size={22} />
            </button>


            {/* OWNER HEADER */}

            <div className="ownerprofileheader">

              <div className="owneravatarlarge">
                {selectedOwner.fullName?.[0]
                  ?.toUpperCase() || (
                    <Users size={34} />
                  )}
              </div>

              <div className="ownerheading">

                <p className="eyebrow">
                  PROPERTY OWNER
                </p>

                <h3>
                  {selectedOwner.fullName ||
                    'Owner'}
                </h3>

                <p>
                  @{selectedOwner.username}
                </p>

              </div>

            </div>


            {/* PERSONAL DETAILS */}

            <h4 className="ownersecttitle">
              Personal Details
            </h4>

            <div className="ownerdetailsgrid">

              {/* FULL NAME */}

              <div>
                <span>
                  Full Name
                </span>

                <strong>
                  {selectedOwner.fullName ||
                    'Not available'}
                </strong>
              </div>


              {/* EMAIL */}

              <div>
                <span>
                  Email Address
                </span>

                <strong>
                  {selectedOwner.email ||
                    'Not available'}
                </strong>
              </div>


              {/* PHONE */}

              <div>
                <span>
                  Phone Number
                </span>

                <strong>
                  {selectedOwner.phone ||
                    'Not available'}
                </strong>
              </div>


              {/* USERNAME */}

              <div>
                <span>
                  Username
                </span>

                <strong>
                  {selectedOwner.username ||
                    'Not available'}
                </strong>
              </div>


              {/* USER ID */}

              <div>
                <span>
                  User ID
                </span>

                <strong>
                  #{selectedOwner.userId}
                </strong>
              </div>


              {/* ROLE */}

              <div>
                <span>
                  Account Role
                </span>

                <strong className="ownerrole">
                  {selectedOwner.userRole ||
                    'OWNER'}
                </strong>
              </div>


              {/* CREATED DATE */}

              <div>
                <span>
                  Account Created
                </span>

                <strong>
                  {selectedOwner.createdAt
                    ? new Date(
                        selectedOwner.createdAt
                      ).toLocaleDateString()
                    : 'Not available'}
                </strong>
              </div>

            </div>

          </div>
        </Modal>
      )}
      {/* ================================================= */}
      {/* PLACE DETAILS MODAL */}
      {/* ================================================= */}

      {selectedPlace && (
        <Modal
          title={selectedPlace.name}
          close={() =>
            setSelectedPlace(null)
          }
        >
          <div className="adminplacedetails">

            <button
              type="button"
              className="adminmodalclose"
              onClick={() =>
                setSelectedPlace(null)
              }
              aria-label="Close"
            >
              <X size={22} />
            </button>

            {selectedPlace.photoUrls?.length > 0 ? (
              <div className="adminplacephotos">
                {selectedPlace.photoUrls.map(
                  (photo, index) => (
                    <img
                      key={index}
                      src={resolveImageUrl(photo)}
                      alt={`${selectedPlace.name} ${
                        index + 1
                      }`}
                    />
                  )
                )}
              </div>
            ) : (
              <div className="adminnophotos">
                No photos available for this property.
              </div>
            )}

            <div className="adminplacedetailgrid">

              <div>
                <span>Owner</span>

                <strong>
                  {selectedPlace.ownerName ||
                    `Owner #${selectedPlace.ownerId}`}
                </strong>
              </div>

              <div>
                <span>Status</span>

                <strong>
                  {selectedPlace.status}
                </strong>
              </div>

              <div>
                <span>Category</span>

                <strong>
                  {selectedPlace.category}
                </strong>
              </div>

              <div>
                <span>City</span>

                <strong>
                  {selectedPlace.city}
                </strong>
              </div>

            </div>

            <div className="adminplaceinfo">

              <h4>Address</h4>

              <p>
                {selectedPlace.address ||
                  'No address provided.'}
              </p>

              <h4>Description</h4>

              <p>
                {selectedPlace.description ||
                  'No description provided.'}
              </p>

              <h4>Ticket Prices</h4>

              <div className="adminpricegrid">

                <div>
                  <span>Adult</span>

                  <strong>
                    {money(
                      selectedPlace.adultTicketPrice
                    )}
                  </strong>
                </div>

                <div>
                  <span>Child</span>

                  <strong>
                    {money(
                      selectedPlace.childTicketPrice ??
                        selectedPlace.adultTicketPrice
                    )}
                  </strong>
                </div>

                <div>
                  <span>Senior</span>

                  <strong>
                    {money(
                      selectedPlace.seniorTicketPrice ??
                        selectedPlace.adultTicketPrice
                    )}
                  </strong>
                </div>

              </div>
            </div>
          </div>
        </Modal>
      )}
    </>
  );
}