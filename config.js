// Isi dari Supabase Project Settings > API. Jangan pernah menaruh service_role key di frontend.
window.ELVANO_CONFIG = {
  supabaseUrl: "https://PROJECT_ID.supabase.co",
  supabaseAnonKey: "YOUR_SUPABASE_ANON_KEY",
  whatsapp: "6281220262827",
  businessName: "Elvano Station"
};
window.elvanoReady = () => window.ELVANO_CONFIG.supabaseUrl.includes(".supabase.co") && !window.ELVANO_CONFIG.supabaseUrl.includes("PROJECT_ID") && !window.ELVANO_CONFIG.supabaseAnonKey.includes("YOUR_");
