"use client"

import type { Emergency } from "@/app/page"
import { EmergencyCard } from "@/components/emergency-card"

interface EmergencyDashboardProps {
  emergencies: Emergency[]
}

export function EmergencyDashboard({ emergencies }: EmergencyDashboardProps) {
  const criticalEmergencies = emergencies.filter((e) => e.priority === "critical")
  const urgentEmergencies = emergencies.filter((e) => e.priority === "urgent")
  const stableEmergencies = emergencies.filter((e) => e.priority === "stable")

  return (
    <div className="space-y-6">
      {criticalEmergencies.length > 0 && (
        <div>
          <div className="mb-3 flex items-center gap-2">
            <div className="h-3 w-3 animate-pulse rounded-full bg-critical" />
            <h2 className="font-mono text-xl font-semibold text-foreground">Críticos ({criticalEmergencies.length})</h2>
          </div>
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {criticalEmergencies.map((emergency) => (
              <EmergencyCard key={emergency.id} emergency={emergency} />
            ))}
          </div>
        </div>
      )}

      {urgentEmergencies.length > 0 && (
        <div>
          <div className="mb-3 flex items-center gap-2">
            <div className="h-3 w-3 rounded-full bg-urgent" />
            <h2 className="font-mono text-xl font-semibold text-foreground">Urgentes ({urgentEmergencies.length})</h2>
          </div>
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {urgentEmergencies.map((emergency) => (
              <EmergencyCard key={emergency.id} emergency={emergency} />
            ))}
          </div>
        </div>
      )}

      {stableEmergencies.length > 0 && (
        <div>
          <div className="mb-3 flex items-center gap-2">
            <div className="h-3 w-3 rounded-full bg-stable" />
            <h2 className="font-mono text-xl font-semibold text-foreground">Estables ({stableEmergencies.length})</h2>
          </div>
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {stableEmergencies.map((emergency) => (
              <EmergencyCard key={emergency.id} emergency={emergency} />
            ))}
          </div>
        </div>
      )}

      {emergencies.length === 0 && (
        <div className="flex min-h-[400px] items-center justify-center rounded-lg border-2 border-dashed border-border bg-muted/20">
          <div className="text-center">
            <p className="text-lg font-medium text-muted-foreground">No hay emergencias activas</p>
            <p className="mt-1 text-sm text-muted-foreground">Las nuevas emergencias aparecerán automáticamente</p>
          </div>
        </div>
      )}
    </div>
  )
}
