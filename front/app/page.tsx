"use client"

import { useState, useEffect, useCallback, useRef } from "react"
import { EmergencyDashboard } from "@/components/emergency-dashboard"
import { EmergencyStats } from "@/components/emergency-stats"
import { ControlPanel } from "@/components/control-panel"
import { NewEmergencyDialog } from "@/components/new-emergency-dialog"
import { SystemStatusDialog } from "@/components/system-status-dialog"
import { Activity } from "lucide-react"

export type Priority = "critical" | "urgent" | "stable"

export interface Emergency {
  id: string
  patientName: string
  age: number
  condition: string
  priority: Priority
  location: string
  timestamp: Date
  status: "pending" | "in-progress" | "resolved"
  assignedTo?: string
}

// Helper to map backend severity to frontend priority
const mapSeverityToPriority = (severity: string): Priority => {
  switch (severity) {
    case "CRITICAL": return "critical"
    case "SERIOUS": return "urgent"
    case "MODERATE": return "stable"
    case "MINOR": return "stable"
    default: return "stable"
  }
}

// Helper to map backend status to frontend status
const mapStatusToStatus = (status: string): "pending" | "in-progress" | "resolved" => {
  switch (status) {
    case "RECEIVED":
    case "TRIAGED":
      return "pending"
    case "RESOURCES_ASSIGNED":
    case "IN_PROGRESS":
    case "TRANSPORTING":
      return "in-progress"
    case "COMPLETED":
      return "resolved"
    default:
      return "pending"
  }
}

export default function Page() {
  const [emergencies, setEmergencies] = useState<Emergency[]>([])
  const [isSimulationActive, setIsSimulationActive] = useState(false)
  const [showNewEmergencyDialog, setShowNewEmergencyDialog] = useState(false)
  const [showSystemStatusDialog, setShowSystemStatusDialog] = useState(false)
  const systemStartTime = useRef(new Date())

  // Polling function
  const fetchEmergencies = useCallback(async () => {
    try {
      const response = await fetch("http://localhost:8080/api/emergencies")
      if (!response.ok) return
      const data = await response.json()

      const mappedEmergencies: Emergency[] = data.map((e: any) => ({
        id: e.id.toString(),
        patientName: "Paciente " + e.id, // Backend doesn't have names
        age: 30 + (e.id % 50), // Fake age based on ID
        condition: e.description,
        priority: mapSeverityToPriority(e.severity),
        location: e.location,
        timestamp: new Date(e.createdAt[0], e.createdAt[1] - 1, e.createdAt[2], e.createdAt[3], e.createdAt[4], e.createdAt[5]), // LocalDateTime array to Date
        status: mapStatusToStatus(e.status),
        assignedTo: e.assignedAmbulanced !== -1 ? `Amb ${e.assignedAmbulanced}` : undefined
      }))

      // Sort by ID desc to show newest first
      setEmergencies(mappedEmergencies.sort((a, b) => Number(b.id) - Number(a.id)))
    } catch (error) {
      console.error("Error fetching emergencies:", error)
    }
  }, [])

  // Fetch stats to check simulation status
  const fetchStats = useCallback(async () => {
    try {
      const response = await fetch("http://localhost:8080/api/stats")
      if (response.ok) {
        const data = await response.json()
        setIsSimulationActive(data.autoSimulationEnabled)
      }
    } catch (error) {
      console.error("Error fetching stats:", error)
    }
  }, [])

  useEffect(() => {
    fetchEmergencies()
    fetchStats()
    const interval = setInterval(() => {
      fetchEmergencies()
      fetchStats()
    }, 2000)
    return () => clearInterval(interval)
  }, [fetchEmergencies, fetchStats])

  const handleManualEmergency = async (emergencyData: { patientName: string; age: number; condition: string; priority: Priority; location: string }) => {
    // Map frontend priority to backend severity
    let severity = "MODERATE"
    if (emergencyData.priority === "critical") severity = "CRITICAL"
    if (emergencyData.priority === "urgent") severity = "SERIOUS"

    try {
      await fetch("http://localhost:8080/api/emergencies", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          severity: severity,
          location: emergencyData.location,
          description: emergencyData.condition
        })
      })
      fetchEmergencies()
    } catch (error) {
      console.error("Error reporting emergency:", error)
    }
  }

  const toggleSimulation = async () => {
    try {
      const response = await fetch("http://localhost:8080/api/simulation/toggle", { method: "POST" })
      if (response.ok) {
        const data = await response.json()
        setIsSimulationActive(data.autoSimulationEnabled)
      }
    } catch (error) {
      console.error("Error toggling simulation:", error)
    }
  }

  return (
    <div className="min-h-screen bg-background p-4 md:p-6 lg:p-8">
      <div className="mx-auto max-w-7xl space-y-6">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-critical/10">
              <Activity className="h-6 w-6 text-critical" />
            </div>
            <div>
              <h1 className="font-mono text-3xl font-bold tracking-tight text-foreground md:text-4xl">
                Sistema de Emergencias Médicas
              </h1>
              <p className="mt-1 text-sm text-muted-foreground md:text-base">
                Sistema de Gestión de Emergencias Médicas
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <div
              className={`h-2 w-2 rounded-full ${isSimulationActive ? "animate-pulse bg-green-500" : "bg-yellow-500"}`}
            />
            <span className="text-sm font-medium text-muted-foreground">
              {isSimulationActive ? "Simulación Activa" : "Simulación Pausada"}
            </span>
          </div>
        </div>

        <div className="grid gap-6 lg:grid-cols-4">
          <div className="lg:col-span-1">
            <ControlPanel
              isSimulationActive={isSimulationActive}
              onToggleSimulation={toggleSimulation}
              onOpenNewEmergency={() => setShowNewEmergencyDialog(true)}
              onOpenSystemStatus={() => setShowSystemStatusDialog(true)}
            />
          </div>

          <div className="space-y-6 lg:col-span-3">
            <EmergencyStats emergencies={emergencies} />
            <EmergencyDashboard emergencies={emergencies} />
          </div>
        </div>
      </div>

      <NewEmergencyDialog
        open={showNewEmergencyDialog}
        onOpenChange={setShowNewEmergencyDialog}
        onSubmit={handleManualEmergency}
      />

      <SystemStatusDialog
        open={showSystemStatusDialog}
        onOpenChange={setShowSystemStatusDialog}
        emergencies={emergencies}
        isSimulationActive={isSimulationActive}
        systemStartTime={systemStartTime.current}
      />
    </div>
  )
}
