/* eslint-disable */
// AUTO-GENERATED — DO NOT EDIT
// Run migrations to regenerate.

export type Json =
  | string
  | number
  | boolean
  | null
  | { [key: string]: Json | undefined }
  | Json[]

export type Database = {
  // Allows to automatically instantiate createClient with right options
  // instead of createClient<Database, { PostgrestVersion: 'XX' }>(URL, KEY)
  __InternalSupabase: {
    PostgrestVersion: "17.2"
  }
  public: {
    Tables: {
      departments: {
        Row: {
          created_at: string
          factory_id: string
          id: string
          is_demo: boolean
          name: string
          section: string
        }
        ComputedFields: never
        Insert: {
          created_at?: string
          factory_id: string
          id?: string
          is_demo?: boolean
          name: string
          section?: string
        }
        Update: {
          created_at?: string
          factory_id?: string
          id?: string
          is_demo?: boolean
          name?: string
          section?: string
        }
        Relationships: [
          {
            foreignKeyName: "departments_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      dispatches: {
        Row: {
          client_id: string
          consignee: string | null
          created_at: string
          created_by: string
          entry_id: string
          factory_id: string
          id: string
          is_demo: boolean
          lot_no: string
          product_name: string
          qty: number
          size_length: number | null
          size_width: number | null
          thickness_mm: number | null
          vehicle_no: string | null
        }
        ComputedFields: never
        Insert: {
          client_id: string
          consignee?: string | null
          created_at?: string
          created_by?: string
          entry_id: string
          factory_id: string
          id?: string
          is_demo?: boolean
          lot_no?: string
          product_name?: string
          qty: number
          size_length?: number | null
          size_width?: number | null
          thickness_mm?: number | null
          vehicle_no?: string | null
        }
        Update: {
          client_id?: string
          consignee?: string | null
          created_at?: string
          created_by?: string
          entry_id?: string
          factory_id?: string
          id?: string
          is_demo?: boolean
          lot_no?: string
          product_name?: string
          qty?: number
          size_length?: number | null
          size_width?: number | null
          thickness_mm?: number | null
          vehicle_no?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "dispatches_entry_id_fkey"
            columns: ["entry_id"]
            isOneToOne: false
            referencedRelation: "production_entries"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "dispatches_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      factories: {
        Row: {
          code: string
          created_at: string
          id: string
          name: string
        }
        ComputedFields: never
        Insert: {
          code?: string
          created_at?: string
          id?: string
          name: string
        }
        Update: {
          code?: string
          created_at?: string
          id?: string
          name?: string
        }
        Relationships: []
      }
      finishing_batches: {
        Row: {
          bocket_pcs: number | null
          check_thickness: string | null
          client_id: string
          created_at: string
          created_by: string
          entry_id: string
          factory_id: string
          id: string
          is_demo: boolean
          lot_no: string | null
          notes: string | null
          pending_process: number | null
          product_name: string
          production_date: string | null
          pull_source: string | null
          qty_pulled: number
          ready_dispatch: number | null
          repairing_b: number | null
          size_length: number | null
          size_width: number | null
          source_item_id: string | null
          thickness_mm: number | null
        }
        ComputedFields: never
        Insert: {
          bocket_pcs?: number | null
          check_thickness?: string | null
          client_id: string
          created_at?: string
          created_by?: string
          entry_id: string
          factory_id: string
          id?: string
          is_demo?: boolean
          lot_no?: string | null
          notes?: string | null
          pending_process?: number | null
          product_name?: string
          production_date?: string | null
          pull_source?: string | null
          qty_pulled: number
          ready_dispatch?: number | null
          repairing_b?: number | null
          size_length?: number | null
          size_width?: number | null
          source_item_id?: string | null
          thickness_mm?: number | null
        }
        Update: {
          bocket_pcs?: number | null
          check_thickness?: string | null
          client_id?: string
          created_at?: string
          created_by?: string
          entry_id?: string
          factory_id?: string
          id?: string
          is_demo?: boolean
          lot_no?: string | null
          notes?: string | null
          pending_process?: number | null
          product_name?: string
          production_date?: string | null
          pull_source?: string | null
          qty_pulled?: number
          ready_dispatch?: number | null
          repairing_b?: number | null
          size_length?: number | null
          size_width?: number | null
          source_item_id?: string | null
          thickness_mm?: number | null
        }
        Relationships: [
          {
            foreignKeyName: "finishing_batches_entry_id_fkey"
            columns: ["entry_id"]
            isOneToOne: false
            referencedRelation: "production_entries"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "finishing_batches_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "finishing_batches_source_item_id_fkey"
            columns: ["source_item_id"]
            isOneToOne: false
            referencedRelation: "production_items"
            referencedColumns: ["id"]
          },
        ]
      }
      lots: {
        Row: {
          client_id: string
          created_at: string
          created_by: string
          entry_id: string
          factory_id: string
          glue_line: string | null
          good_qty: number
          id: string
          in_time: string | null
          is_demo: boolean
          lot_number: string
          na_value: string | null
          notes: string | null
          out_time: string | null
          ply: string | null
          pressure: string | null
          product_name: string | null
          rejected_qty: number
          rejection_reason: string | null
          size_length: number | null
          size_width: number | null
          temperature: string | null
          thickness_mm: number | null
          total_qty: number
        }
        ComputedFields: never
        Insert: {
          client_id: string
          created_at?: string
          created_by?: string
          entry_id: string
          factory_id: string
          glue_line?: string | null
          good_qty: number
          id?: string
          in_time?: string | null
          is_demo?: boolean
          lot_number?: string
          na_value?: string | null
          notes?: string | null
          out_time?: string | null
          ply?: string | null
          pressure?: string | null
          product_name?: string | null
          rejected_qty: number
          rejection_reason?: string | null
          size_length?: number | null
          size_width?: number | null
          temperature?: string | null
          thickness_mm?: number | null
          total_qty: number
        }
        Update: {
          client_id?: string
          created_at?: string
          created_by?: string
          entry_id?: string
          factory_id?: string
          glue_line?: string | null
          good_qty?: number
          id?: string
          in_time?: string | null
          is_demo?: boolean
          lot_number?: string
          na_value?: string | null
          notes?: string | null
          out_time?: string | null
          ply?: string | null
          pressure?: string | null
          product_name?: string | null
          rejected_qty?: number
          rejection_reason?: string | null
          size_length?: number | null
          size_width?: number | null
          temperature?: string | null
          thickness_mm?: number | null
          total_qty?: number
        }
        Relationships: [
          {
            foreignKeyName: "lots_entry_id_fkey"
            columns: ["entry_id"]
            isOneToOne: false
            referencedRelation: "production_entries"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "lots_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      product_categories: {
        Row: {
          client_id: string
          created_at: string
          factory_id: string
          id: string
          is_demo: boolean
          name: string
        }
        ComputedFields: never
        Insert: {
          client_id: string
          created_at?: string
          factory_id: string
          id?: string
          is_demo?: boolean
          name: string
        }
        Update: {
          client_id?: string
          created_at?: string
          factory_id?: string
          id?: string
          is_demo?: boolean
          name?: string
        }
        Relationships: [
          {
            foreignKeyName: "product_categories_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      production_entries: {
        Row: {
          client_id: string
          consumables: NonNullable<Json>
          created_at: string
          created_by: string
          department_id: string
          downtime_minutes: number
          entry_date: string
          factory_id: string
          finalized_at: string | null
          id: string
          is_demo: boolean
          lot_number: string
          notes: string | null
          pending_qty: number
          produced_qty: number
          rejected_qty: number
          status: string
          target_qty: number
        }
        ComputedFields: never
        Insert: {
          client_id: string
          consumables?: NonNullable<Json>
          created_at?: string
          created_by: string
          department_id: string
          downtime_minutes?: number
          entry_date: string
          factory_id: string
          finalized_at?: string | null
          id?: string
          is_demo?: boolean
          lot_number?: string
          notes?: string | null
          pending_qty?: number
          produced_qty?: number
          rejected_qty?: number
          status?: string
          target_qty?: number
        }
        Update: {
          client_id?: string
          consumables?: NonNullable<Json>
          created_at?: string
          created_by?: string
          department_id?: string
          downtime_minutes?: number
          entry_date?: string
          factory_id?: string
          finalized_at?: string | null
          id?: string
          is_demo?: boolean
          lot_number?: string
          notes?: string | null
          pending_qty?: number
          produced_qty?: number
          rejected_qty?: number
          status?: string
          target_qty?: number
        }
        Relationships: [
          {
            foreignKeyName: "production_entries_department_id_fkey"
            columns: ["department_id"]
            isOneToOne: false
            referencedRelation: "departments"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "production_entries_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      production_items: {
        Row: {
          auto_generated: boolean
          client_id: string
          created_at: string
          created_by: string
          entry_id: string
          factory_id: string
          glue_line: string | null
          id: string
          in_time: string | null
          is_demo: boolean
          na_value: string | null
          out_time: string | null
          pcs: number
          ply: string | null
          product_name: string | null
          rejected_pcs: number
          size_length: number | null
          size_width: number | null
          thickness_mm: number | null
        }
        ComputedFields: never
        Insert: {
          auto_generated?: boolean
          client_id: string
          created_at?: string
          created_by?: string
          entry_id: string
          factory_id: string
          glue_line?: string | null
          id?: string
          in_time?: string | null
          is_demo?: boolean
          na_value?: string | null
          out_time?: string | null
          pcs?: number
          ply?: string | null
          product_name?: string | null
          rejected_pcs?: number
          size_length?: number | null
          size_width?: number | null
          thickness_mm?: number | null
        }
        Update: {
          auto_generated?: boolean
          client_id?: string
          created_at?: string
          created_by?: string
          entry_id?: string
          factory_id?: string
          glue_line?: string | null
          id?: string
          in_time?: string | null
          is_demo?: boolean
          na_value?: string | null
          out_time?: string | null
          pcs?: number
          ply?: string | null
          product_name?: string | null
          rejected_pcs?: number
          size_length?: number | null
          size_width?: number | null
          thickness_mm?: number | null
        }
        Relationships: [
          {
            foreignKeyName: "production_items_entry_id_fkey"
            columns: ["entry_id"]
            isOneToOne: false
            referencedRelation: "production_entries"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "production_items_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      products: {
        Row: {
          category: string
          client_id: string
          created_at: string
          factory_id: string
          id: string
          is_demo: boolean
          name: string
        }
        ComputedFields: never
        Insert: {
          category?: string
          client_id: string
          created_at?: string
          factory_id: string
          id?: string
          is_demo?: boolean
          name: string
        }
        Update: {
          category?: string
          client_id?: string
          created_at?: string
          factory_id?: string
          id?: string
          is_demo?: boolean
          name?: string
        }
        Relationships: [
          {
            foreignKeyName: "products_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
      profiles: {
        Row: {
          created_at: string
          department_id: string | null
          factory_id: string
          full_name: string
          id: string
          phone: string | null
          role: string
        }
        ComputedFields: never
        Insert: {
          created_at?: string
          department_id?: string | null
          factory_id: string
          full_name: string
          id: string
          phone?: string | null
          role: string
        }
        Update: {
          created_at?: string
          department_id?: string | null
          factory_id?: string
          full_name?: string
          id?: string
          phone?: string | null
          role?: string
        }
        Relationships: [
          {
            foreignKeyName: "profiles_department_id_fkey"
            columns: ["department_id"]
            isOneToOne: false
            referencedRelation: "departments"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "profiles_factory_id_fkey"
            columns: ["factory_id"]
            isOneToOne: false
            referencedRelation: "factories"
            referencedColumns: ["id"]
          },
        ]
      }
    }
    Views: {
      [_ in never]: never
    }
    Functions: {
      current_factory_id: { Args: Record<PropertyKey, never>; Returns: string }
      is_admin: { Args: Record<PropertyKey, never>; Returns: boolean }
      is_manager: { Args: Record<PropertyKey, never>; Returns: boolean }
      is_owner: { Args: Record<PropertyKey, never>; Returns: boolean }
      is_supervisor: { Args: Record<PropertyKey, never>; Returns: boolean }
      my_department_id: { Args: Record<PropertyKey, never>; Returns: string }
      set_member_password: {
        Args: { new_password: string; target: string }
        Returns: undefined
      }
      signup_profile: {
        Args: {
          p_factory_code?: string
          p_factory_name?: string
          p_full_name: string
          p_phone?: string
          p_role: string
        }
        Returns: string
      }
    }
    Enums: {
      [_ in never]: never
    }
    CompositeTypes: {
      [_ in never]: never
    }
  }
}

type DatabaseWithoutInternals = Omit<Database, "__InternalSupabase">

type DefaultSchema = DatabaseWithoutInternals[Extract<keyof Database, "public">]

export type Tables<
  DefaultSchemaTableNameOrOptions extends
    | keyof (DefaultSchema["Tables"] & DefaultSchema["Views"])
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
        DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
      DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])[TableName] extends {
      Row: infer R
    }
    ? R
    : never
  : DefaultSchemaTableNameOrOptions extends keyof (DefaultSchema["Tables"] &
        DefaultSchema["Views"])
    ? (DefaultSchema["Tables"] &
        DefaultSchema["Views"])[DefaultSchemaTableNameOrOptions] extends {
        Row: infer R
      }
      ? R
      : never
    : never

export type TablesInsert<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Insert: infer I
    }
    ? I
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Insert: infer I
      }
      ? I
      : never
    : never

export type TablesUpdate<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Update: infer U
    }
    ? U
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Update: infer U
      }
      ? U
      : never
    : never

export type Enums<
  DefaultSchemaEnumNameOrOptions extends
    | keyof DefaultSchema["Enums"]
    | { schema: keyof DatabaseWithoutInternals },
  EnumName extends (DefaultSchemaEnumNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"]
    : never) = never,
> = DefaultSchemaEnumNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"][EnumName]
  : DefaultSchemaEnumNameOrOptions extends keyof DefaultSchema["Enums"]
    ? DefaultSchema["Enums"][DefaultSchemaEnumNameOrOptions]
    : never

export type CompositeTypes<
  PublicCompositeTypeNameOrOptions extends
    | keyof DefaultSchema["CompositeTypes"]
    | { schema: keyof DatabaseWithoutInternals },
  CompositeTypeName extends (PublicCompositeTypeNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"]
    : never) = never,
> = PublicCompositeTypeNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"][CompositeTypeName]
  : PublicCompositeTypeNameOrOptions extends keyof DefaultSchema["CompositeTypes"]
    ? DefaultSchema["CompositeTypes"][PublicCompositeTypeNameOrOptions]
    : never

export const Constants = {
  public: {
    Enums: {},
  },
} as const
