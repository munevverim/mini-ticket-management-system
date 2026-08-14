"use client";

import { Client } from "@stomp/stompjs";
import { useEffect } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { getNotifications, getUnreadNotificationCount, markNotificationRead } from "./notification-api";

function accessToken() {
  return sessionStorage.getItem("accessToken") ?? localStorage.getItem("accessToken") ?? "";
}

export function useNotificationCenter() {
  const queryClient = useQueryClient();
  const notifications = useQuery({ queryKey: ["notifications"], queryFn: getNotifications });
  const unread = useQuery({ queryKey: ["notifications", "unread"], queryFn: getUnreadNotificationCount });
  const markRead = useMutation({
    mutationFn: markNotificationRead,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["notifications"] });
    },
  });

  useEffect(() => {
    const client = new Client({
      brokerURL: process.env.NEXT_PUBLIC_WS_URL ?? "ws://localhost:8080/ws",
      reconnectDelay: 5_000,
      heartbeatIncoming: 10_000,
      heartbeatOutgoing: 10_000,
      beforeConnect: async () => {
        client.connectHeaders = { Authorization: `Bearer ${accessToken()}` };
      },
      onConnect: () => {
        client.subscribe("/user/queue/notifications", () => {
          queryClient.invalidateQueries({ queryKey: ["notifications"] });
        });
      },
    });
    client.activate();
    return () => { void client.deactivate(); };
  }, [queryClient]);

  return {
    notifications: notifications.data?.content ?? [],
    unread: unread.data ?? 0,
    markRead: (id: number) => markRead.mutate(id),
  };
}
