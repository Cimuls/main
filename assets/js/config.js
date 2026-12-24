// Isi dari Supabase Project Settings > API. Jangan pernah menaruh service_role key di frontend.
window.ELVANO_CONFIG = {
  supabaseUrl: "https://qxopfbcsudexodlrkzco.supabase.co",
  supabaseAnonKey: "sb_publishable_z0NZ1r0FN1Mk1nb7o7ZgLQ_pJsQezBm",
  whatsapp: "6281220262827",
  businessName: "Elvano Station"
};
window.elvanoReady = () => window.ELVANO_CONFIG.supabaseUrl.includes(".supabase.co") && !window.ELVANO_CONFIG.supabaseUrl.includes("PROJECT_ID") && !window.ELVANO_CONFIG.supabaseAnonKey.includes("YOUR_");
