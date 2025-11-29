"use client"

import type { Emergency } from "@/app/page"
import { Card, CardContent } from "@/components/ui/card"
import { AlertTriangle, Activity, CheckCircle2, Users } from "lucide-react"

interface EmergencyStatsProps {
  emergencies: Emergency[]
}

export function EmergencyStats({ emergencies }: EmergencyStatsProps) {
  const stats = {
    total: emergencies.length,
    critical: emergencies.filter((e) => e.priority === "critical").length,
    inProgress: emergencies.filter((e) => e.status === "in-progress").length,
    resolved: emergencies.filter((e) => e.status === "resolved").length,
  }

  return (
    <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
      <Card className="border-border/50 bg-card">
        <CardContent className="flex items-center gap-4 p-6">
          <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-primary/10">
            <Users className="h-6 w-6 text-primary" />
          </div>
          <div>
            <p className="text-sm font-medium text-muted-foreground">Total</p>
            <p className="text-2xl font-bold text-foreground">{stats.total}</p>
          </div>
        </CardContent>
      </Card>

      <Card className="border-critical/30 bg-card">
        <CardContent className="flex items-center gap-4 p-6">
          <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-critical/10">
            <AlertTriangle className="h-6 w-6 text-critical" />
          </div>
          <div>
            <p className="text-sm font-medium text-muted-foreground">Críticos</p>
            <p className="text-2xl font-bold text-foreground">{stats.critical}</p>
          </div>
        </CardContent>
      </Card>

      <Card className="border-urgent/30 bg-card">
        <CardContent className="flex items-center gap-4 p-6">
          <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-urgent/10">
            <Activity className="h-6 w-6 text-urgent" />
          </div>
          <div>
            <p className="text-sm font-medium text-muted-foreground">En Progreso</p>
            <p className="text-2xl font-bold text-foreground">{stats.inProgress}</p>
          </div>
        </CardContent>
      </Card>

      <Card className="border-stable/30 bg-card">
        <CardContent className="flex items-center gap-4 p-6">
          <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-stable/10">
            <CheckCircle2 className="h-6 w-6 text-stable" />
          </div>
          <div>
            <p className="text-sm font-medium text-muted-foreground">Resueltos</p>
            <p className="text-2xl font-bold text-foreground">{stats.resolved}</p>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
