import { useEffect, useState } from "react"
import { toast } from "sonner"

interface Vehicle {
  id: string;
  make: string;
  model: string;
  transmission: string;
  licensePlate: string;
  seats: number;
  doors: number;
  payloadCapacity: number;
  cargoVolume: number;
  fuelType: "PETROL" | "DIESEL" | "ELECTRIC" | "HYBRID";
  status: "AVAILABLE" | "RENTED" | "INACTIVE";
}

interface Reservation {
  id: string;
  reservationNumber: string;
  startDateTime: string;
  endDateTime: string;
  status: "PROVISIONAL" | "CONFIRMED" | "ACTIVE" | "COMPLETED" | "CANCELLED";
  vehicleId: string;
  employeeId: string;
}

const VehicleItem = ({ vehicle, onSelect, isSelected }: {
  vehicle: Vehicle;
  isSelected: boolean;
  onSelect: () => void;
}) => (
  <div
    className={`min-w-0 flex-1 cursor-pointer px-4 py-4
      outline-[#1b5947] transition-colors
      ${isSelected ? "bg-[#dcefd5]" : "hover:bg-[#edf5e8]"}`}
    onClick={onSelect}
    role="button"
    tabIndex={0}
    onKeyDown={(event) => {
      if (event.key === "Enter" || event.key === " ") {
        event.preventDefault()
        onSelect()
      }
    }}
  >
    <div className="flex items-start justify-between gap-3">
<div className="grid flex-1 grid-cols-2 items-center gap-2 text-sm text-[#526c61] lg:grid-cols-5">
  <h3 className="col-span-2 text-base font-bold text-[#103f40] lg:col-span-1">
    {vehicle.make} {vehicle.model}
  </h3>
  <span className="lg:text-right">{vehicle.licensePlate}</span>
  <span className="lg:text-right">{vehicle.seats} seats</span>
  <span className="lg:text-right">{vehicle.transmission}</span>
  <span className="lg:text-right">{vehicle.fuelType}</span>
</div>
      </div>
  </div>
)

const reservationDateFormat = new Intl.DateTimeFormat("de-CH", {
  day: "2-digit", month: "2-digit", year: "numeric",
  hour: "2-digit", minute: "2-digit",
});

const reservationStatusColors: Record<Reservation["status"], string> = {
  PROVISIONAL: "bg-amber-100 text-amber-900",
  CONFIRMED: "bg-emerald-100 text-emerald-900",
  ACTIVE: "bg-blue-100 text-blue-900",
  COMPLETED: "bg-slate-100 text-slate-700",
  CANCELLED: "bg-rose-100 text-rose-900",
};

const actionButtonClass = "cursor-pointer font-semibold text-[#1b5947] hover:underline disabled:cursor-wait disabled:opacity-50";

const ReservationItem = ({ reservation, vehicle, busy, onConfirm, onCancel, onPickUp, onReturn }: {
  reservation: Reservation;
  vehicle: Vehicle | undefined;
  busy: boolean;
  onConfirm: () => void;
  onCancel: () => void;
  onPickUp: () => void;
  onReturn: () => void;
}) => (
  <div className="border-b border-[#d9e4d9] px-4 py-4">
    <div className="flex items-start justify-between gap-3">
      <div className="grid min-w-0 flex-1 grid-cols-2 items-center gap-x-4 gap-y-2 text-sm text-[#526c61] lg:grid-cols-[1.4fr_1.2fr_1.2fr_1fr_10rem]">
        <h3 className="col-span-2 text-base font-bold text-[#103f40] lg:col-span-1">
          {vehicle ? `${vehicle.make} ${vehicle.model}` : "Vehicle not found"}
        </h3>
        <div>
          <span className="block text-xs font-semibold">From</span>
          <time dateTime={reservation.startDateTime}>{reservationDateFormat.format(new Date(reservation.startDateTime))}</time>
        </div>
        <div>
          <span className="block text-xs font-semibold">Until</span>
          <time dateTime={reservation.endDateTime}>{reservationDateFormat.format(new Date(reservation.endDateTime))}</time>
        </div>
        <span
          className={`col-span-2 justify-self-start rounded-full px-3 py-1 text-xs font-semibold lg:col-span-1 ${reservationStatusColors[reservation.status]}`}
        >
          {reservation.status}
        </span>
        <div className="col-span-2 flex justify-end gap-4 lg:col-span-1">
          {reservation.status === "PROVISIONAL" && (
            <button type="button" disabled={busy} onClick={onConfirm} className={actionButtonClass}>
              Confirm
            </button>
          )}
          {reservation.status === "CONFIRMED" && (
            <button type="button" disabled={busy} onClick={onPickUp} className={actionButtonClass}>
              Pick Up
            </button>
          )}
          {(reservation.status === "PROVISIONAL" || reservation.status === "CONFIRMED") && (
            <button type="button" disabled={busy} onClick={onCancel} className={actionButtonClass}>
              Cancel
            </button>
          )}
          {reservation.status === "ACTIVE" && (
            <button type="button" disabled={busy} onClick={onReturn} className={actionButtonClass}>
              Return
            </button>
          )}
        </div>
      </div>
    </div>
  </div>
)


const VehicleDetails = ({ vehicle, onSelect } : { vehicle: Vehicle; onSelect: () => void }) => (
<div className="mt-5 flex flex-wrap items-center justify-between gap-4 border-t border-[#d9e4d9] pt-5">
  <div>
    <h3 className="text-base font-bold text-[#103f40]">
      {vehicle.make} {vehicle.model}
    </h3>
    <p className="text-sm text-[#526c61]">
      {vehicle.licensePlate} · {vehicle.seats} seats · {vehicle.fuelType}
    </p>
  </div>

  <button
    type="button"
    onClick={onSelect}
    className="rounded-lg bg-[#1b5947] px-5 py-2 font-medium text-white hover:bg-[#0d3f36]"
  >
    Reserve
  </button>
</div>
)

const ReservationForm = ({ startDateTime, endDateTime, setStartDateTime, setEndDateTime, attempted }: { startDateTime: string, endDateTime: string, setStartDateTime: (value: string) => void, setEndDateTime: (value: string) => void, attempted: boolean }) => {

  return (

    <div>
      <h3 className="mb-4 text-xl font-bold text-[#103f40]">
        New Reservation
      </h3>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="start" className="mb-1 block text-sm font-medium">
            From
          </label>
          <input
            id="start"
            type="datetime-local"
            value={startDateTime}
            max={endDateTime}
            onChange={(event) => setStartDateTime(event.target.value)}
            className={`w-full rounded-lg border border-[#a4bcad] bg-[#f3f8f1] accent-[#1b5947] outline-[#1b5947] p-2 focus:text-[#103f40] ${startDateTime === "" ? "text-transparent" : "text-[#103f40]"}`}
          />
          {attempted && !startDateTime && (
            <p className="text-[#a1342c] text-sm mt-1">Please enter a start date.</p>
          )}
        </div>

        <div>
          <label htmlFor="end" className="mb-1 block text-sm font-medium">
            Until
          </label>
          <input
            id="end"
            type="datetime-local"
            value={endDateTime}
            min={startDateTime}
            onChange={(event) => setEndDateTime(event.target.value)}
            className={`w-full rounded-lg border border-[#a4bcad] bg-[#f3f8f1] accent-[#1b5947] outline-[#1b5947] p-2 focus:text-[#103f40] ${startDateTime === "" ? "text-transparent" : "text-[#103f40]"}`}
          />
          {attempted && !endDateTime && (
            <p className="text-[#a1342c] text-sm mt-1">Please enter an end date.</p>
          )}
          {startDateTime && endDateTime && new Date(startDateTime) >= new Date(endDateTime) && (
            <p className="text-[#a1342c] text-sm mt-1">End date must be after start date.</p>
          )}
        </div>
      </div>
    </div>
  )
};

async function reserveVehicle(startDateTime: string, endDateTime: string, employeeId: string, vehicleId: string) {
  if (!startDateTime || !endDateTime || new Date(startDateTime) >= new Date(endDateTime)) {
    toast.error("Invalid reservation period!");
    return;
  } else {
    const response = await fetch(`/reservations?employeeId=${employeeId}`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        vehicleId: vehicleId,
        startDateTime: startDateTime,
        endDateTime: endDateTime
      })
    });

    if (!response.ok) {
      toast.error("Failed to reserve vehicle!");
      return;
    }
    toast.success("Vehicle reserved successfully!");
    return true;
  }
}

export default function HomePage() {
  const [employeeId, setEmployeeId] = useState("demo-employee-1");
  const [activeView, setActiveView] = useState<"new" | "my">("new");
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [reservationLoading, setReservationLoading] = useState(true);
  const [reservationFailed, setReservationFailed] = useState(false);
  const [reservationVersion, setReservationVersion] = useState(0);
  const [actionPending, setActionPending] = useState(false);

  const [attempted, setAttempted] = useState(false);
  const [selectedVehicleId, setSelectedVehicleId] = useState("");
  const visibleVehicles = vehicles.filter(vehicle => vehicle.status !== "INACTIVE");
  const selectedVehicle = visibleVehicles.find(vehicle => vehicle.id === selectedVehicleId);
  const isAdmin = employeeId === "demo-admin";
  const [deactivating, setDeactivating] = useState(false);

  const [vehicleVersion, setVehicleVersion] = useState(0);

  function reloadReservations() {
    setReservationFailed(false);
    setReservationLoading(true);
    setReservationVersion(version => version + 1);
  }

  function confirmReservation(id: string) {
    return updateReservation(id, "confirm", "Reservation confirmed.", "Could not confirm reservation.");
  }

  function cancelReservation(id: string) {
    return updateReservation(id, "cancel", "Reservation cancelled.", "Could not cancel reservation.");
  }

  function pickUpVehicle(id: string) {
    return updateReservation(id, "pickup", "Vehicle picked up.", "Could not pick up vehicle.");
  }

  function returnVehicle(id: string) {
    return updateReservation(id, "return", "Vehicle returned.", "Could not return vehicle.");
  }

  async function updateReservation(
    id: string,
    action: "confirm" | "cancel" | "pickup" | "return",
    successMessage: string,
    errorMessage: string,
  ) {
    if (actionPending) return;
    setActionPending(true);
    try {
      const response = await fetch(`/reservations/${encodeURIComponent(id)}/${action}`, {
        method: "PATCH",
      });
      if (!response.ok) {
        toast.error(errorMessage);
        return;
      }

      toast.success(successMessage);
      reloadReservations();
      if (action === "pickup" || action === "return") {
        setVehicleVersion(version => version + 1);
      }
    } catch {
      toast.error("Could not reach the server. Please try again.");
    } finally {
      setActionPending(false);
    }
  }

  useEffect(() => {
    let ignore = false;

    async function loadReservations() {
      try {
        const response = await fetch(`/reservations?employeeId=${encodeURIComponent(employeeId)}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const data: Reservation[] = await response.json();
        if (!Array.isArray(data)) throw new Error("Expected a reservation list");
        if (!ignore) setReservations(data);
      } catch {
        if (!ignore) setReservationFailed(true);
      } finally {
        if (!ignore) setReservationLoading(false);
      }
    }

    loadReservations();
    return () => { ignore = true; };
  }, [employeeId, reservationVersion]);

  const [loading, setLoading] = useState(true);
  const [loadFailed, setLoadFailed] = useState(false);

  useEffect(() => {
    let ignore = false;
    async function loadVehicles() {
      try {
        const response = await fetch("/vehicles");
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        const data: Vehicle[] = await response.json();
        if (!Array.isArray(data)) throw new Error("Expected a vehicle list");
        if (!ignore) {
          setVehicles(data);
          setLoadFailed(false);
        }
      } catch {
        if (!ignore) setLoadFailed(true);
      } finally {
        if (!ignore) setLoading(false);
      }
    }

    loadVehicles();
    return () => { ignore = true; };
  }, [vehicleVersion]);

  async function deactivateVehicle(vehicle: Vehicle) {
    if (!isAdmin || deactivating || vehicle.status !== "AVAILABLE") return;
    if (!window.confirm(`Deactivate ${vehicle.make} ${vehicle.model} (${vehicle.licensePlate})? It will disappear from New Reservation.`)) return;

    setDeactivating(true);
    try {
      const response = await fetch(`/vehicles/${encodeURIComponent(vehicle.id)}/deactivate?employeeId=${encodeURIComponent(employeeId)}`, {
        method: "PATCH",
      });
      if (!response.ok) {
        toast.error(response.status === 409
          ? "Vehicle is not available or still has open reservations."
          : "Could not deactivate vehicle.");
        return;
      }

      setVehicles(current => current.map(car =>
        car.id === vehicle.id ? { ...car, status: "INACTIVE" } : car
      ));
      setSelectedVehicleId(current => current === vehicle.id ? "" : current);
      setVehicleVersion(version => version + 1);
      toast.success("Vehicle deactivated.");
    } catch {
      toast.error("Could not reach the server. Please try again.");
    } finally {
      setDeactivating(false);
    }
  }
  const [startDateTime, setStartDateTime] = useState("");
  const [endDateTime, setEndDateTime] = useState("");

  return (
    <div className="flex h-dvh flex-col">
    <nav className="flex items-center justify-between flex-wrap gap-3 bg-linear-to-br from-[#0d3f36] via-[#1b5947] to-[#447961] p-6 rounded xl">

      <div className="flex items-center flex-shrink-0 text-white mr-6">
        <svg className="fill-current h-8 w-8 mr-2" width="54" height="54" viewBox="0 0 54 54" xmlns="http://www.w3.org/2000/svg"><path d="M13.5 22.1c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05zM0 38.3c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05z"/></svg>
        <span className="font-semibold text-xl tracking-tight">Go - Car reservation</span>
      </div>
      <label className="ml-auto flex items-center gap-3 text-sm font-medium text-white">
        <span className="sr-only">Demo user</span>
        <select
          className="cursor-pointer rounded-md bg-[#e4f1e3] px-3 py-2 text-[#0d3f36] focus-visible:outline-2 focus-visible:outline-white"
          value={employeeId}
          onChange={(event) => {
            setEmployeeId(event.target.value);
            setReservations([]);
            setReservationLoading(true);
            setReservationFailed(false);
            setSelectedVehicleId("");
            setStartDateTime("");
            setEndDateTime("");
            setAttempted(false);
          }}
        >
          <option value="demo-employee-1">Employee 1</option>
          <option value="demo-employee-2">Employee 2</option>
          <option value="demo-admin">Admin</option>
        </select>
      </label>
    </nav>
    <div className="my-5 min-h-0 flex flex-col gap-5 bg-[#f5f5ef]">
      <div role="group" className="grid shrink-0 grid-cols-2 gap-1 rounded-2xl bg-[#e1e9de] p-1">
        <button
          type="button"
          aria-pressed={activeView === "new"}
          onClick={() => setActiveView("new")}
          className="cursor-pointer rounded-xl px-2 py-3 text-sm font-semibold text-[#103f40] hover:bg-white/50 aria-pressed:bg-[#185542] aria-pressed:text-white aria-pressed:hover:bg-[#185542]"
        >
          New Reservation
        </button>
        <button
          type="button"
          aria-pressed={activeView === "my"}
          onClick={() => setActiveView("my")}
          className="cursor-pointer rounded-xl px-2 py-3 text-sm font-semibold text-[#103f40] hover:bg-white/50 aria-pressed:bg-[#185542] aria-pressed:text-white aria-pressed:hover:bg-[#185542]"
        >
          My Reservations
        </button>
      </div>

      {activeView === "my" ? (
        <div className="flex min-h-56 flex-col rounded-xl border border-[#d9e4d9] bg-white p-5 shadow-sm">
          <h3 className="mb-4 text-xl font-bold text-[#103f40]">
            My Reservations
          </h3>
          <div className="grid min-h-0 grid-cols-1 auto-rows-max content-start overflow-y-auto [scrollbar-width:none]">

            {reservationLoading && <p role="status">Loading reservations...</p>}
            {reservationFailed && <p role="alert">Could not load reservations.</p>}
            {!reservationLoading && !reservationFailed && reservations.length === 0 && (
              <p role="status">No reservations yet.</p>
            )}
            {reservations.map(reservation => (
              <ReservationItem
                key={reservation.id}
                reservation={reservation}
                vehicle={vehicles.find(v => v.id === reservation.vehicleId)}
                busy={actionPending || reservationLoading}
                onConfirm={() => confirmReservation(reservation.id)}
                onCancel={() => cancelReservation(reservation.id)}
                onPickUp={() => pickUpVehicle(reservation.id)}
                onReturn={() => returnVehicle(reservation.id)}
              />
            ))}
          </div>
        </div>
      ) : (
        <>
          <div className="rounded-xl border border-[#d9e4d9] bg-white p-5 shadow-sm">
            <ReservationForm attempted={attempted} startDateTime={startDateTime} endDateTime={endDateTime} setStartDateTime={setStartDateTime} setEndDateTime={setEndDateTime} />
            {selectedVehicle && (
              <VehicleDetails vehicle={selectedVehicle} onSelect={async () => {
                setAttempted(true);
                if (startDateTime && endDateTime && new Date(startDateTime) < new Date(endDateTime)) {
                  const saved = await reserveVehicle(startDateTime, endDateTime, employeeId, selectedVehicleId);
                  if (saved) reloadReservations();
                }
              }} />
            )}
          </div>

          <div className="flex min-h-56 flex-col rounded-xl border border-[#d9e4d9] bg-white p-5 shadow-sm">

            <h3 className="mb-4 text-xl font-bold text-[#103f40]">
              Vehicles
            </h3>
            <div className="grid min-h-0 grid-cols-1 auto-rows-max content-start overflow-y-auto [scrollbar-width:none]">

              {loading && <p role="status">Loading vehicles...</p>}
              {loadFailed && <p role="alert">Could not load vehicles. Please reload the page.</p>}
              {!loading && !loadFailed && visibleVehicles.length === 0 && (
                <p role="status">No vehicles found.</p>
              )}
              {visibleVehicles.map(vehicle => (
                <div key={vehicle.id} className={`flex items-center border-b border-[#d9e4d9] ${isAdmin ? "pl-1" : ""}`}>
                  <VehicleItem
                    vehicle={vehicle}
                    isSelected={vehicle.id === selectedVehicleId}
                    onSelect={() => setSelectedVehicleId(vehicle.id)}
                  />
                  {isAdmin && (
                    <button
                      type="button"
                      className="ml-3 mr-2 shrink-0 cursor-pointer rounded-lg bg-red-700 px-3 py-2 text-sm font-semibold text-white hover:bg-red-800 disabled:cursor-not-allowed disabled:opacity-50"
                      disabled={deactivating || vehicle.status === "RENTED"}
                      onClick={() => deactivateVehicle(vehicle)}
                    >
                      Deactivate
                    </button>
                  )}
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </div>
    </div>
  )
}