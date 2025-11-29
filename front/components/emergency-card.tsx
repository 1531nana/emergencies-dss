"use client"
import type { Emergency } from "@/app/page"
import { Card, CardContent, CardHeader } from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { Clock, MapPin, User, CheckCircle2 } from "lucide-react"
import { cn } from "@/lib/utils"

interface EmergencyCardProps {
  emergency: Emergency
}

export function EmergencyCard({ emergency }: EmergencyCardProps) {
  const priorityColors = {
    critical: "bg-critical text-critical-foreground",
    urgent: "bg-urgent text-urgent-foreground",
    stable: "bg-stable text-stable-foreground",
  }

  const statusLabels = {
    pending: "Pendiente",
    "in-progress": "En Progreso",
    resolved: "Resuelto",
  }

  const statusColors = {
    pending: "bg-yellow-500/10 text-yellow-700 dark:text-yellow-400 border-yellow-500/20",
    "in-progress": "bg-blue-500/10 text-blue-700 dark:text-blue-400 border-blue-500/20",
    resolved: "bg-green-500/10 text-green-700 dark:text-green-400 border-green-500/20",
  }

  const getTimeAgo = (date: Date) => {
    const minutes = Math.floor((Date.now() - date.getTime()) / 60000)
    if (minutes < 1) return "Ahora"
    if (minutes < 60) return `Hace ${minutes} min`
    const hours = Math.floor(minutes / 60)
    return hours === 1 ? "Hace 1 hora" : `Hace ${hours} horas`
  }

  return (
    <Card
      className={cn(
        "relative overflow-hidden transition-all",
        emergency.priority === "critical" && "ring-2 ring-critical/50",
        emergency.status === "resolved" && "opacity-60",
      )}
    >
      <div
        className={cn(
          "absolute left-0 top-0 h-full w-1",
          emergency.priority === "critical" && "bg-critical",
          emergency.priority === "urgent" && "bg-urgent",
          emergency.priority === "stable" && "bg-stable",
        )}
      />

      <CardHeader className="pb-3">
        <div className="flex items-start justify-between gap-2">
          <div className="flex-1">
            <h3 className="font-semibold text-card-foreground">{emergency.patientName}</h3>
            <p className="text-sm text-muted-foreground">{emergency.age} años</p>
          </div>
          <Badge className={cn("font-mono text-xs", priorityColors[emergency.priority])}>
            {emergency.priority.toUpperCase()}
          </Badge>
        </div>
      </CardHeader>

      <CardContent className="space-y-3">
        <div className="space-y-2">
          <p className="text-sm font-medium text-card-foreground">{emergency.condition}</p>

          <div className="flex items-center gap-2 text-xs text-muted-foreground">
            <MapPin className="h-3.5 w-3.5" />
            {emergency.location}
          </div>

          <div className="flex items-center gap-2 text-xs text-muted-foreground">
            <Clock className="h-3.5 w-3.5" />
            {getTimeAgo(emergency.timestamp)}
          </div>

          {emergency.assignedTo && (
            <div className="flex items-center gap-2 text-xs text-muted-foreground">
              <User className="h-3.5 w-3.5" />
              {emergency.assignedTo}
            </div>
          )}
        </div>

        <div className="flex items-center gap-2">
          {emergency.status === "resolved" && <CheckCircle2 className="h-4 w-4 text-green-600" />}
          <Badge variant="outline" className={cn("text-xs font-medium", statusColors[emergency.status])}>
            {statusLabels[emergency.status]}
          </Badge>
        </div>
      </CardContent>
    </Card>
  )
}
