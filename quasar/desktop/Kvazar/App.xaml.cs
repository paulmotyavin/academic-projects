using FireSharp.Config;
using System.Security.Cryptography;
using System.Text;
using System;
using System.Windows;

namespace Kvazar
{
    /// <summary>
    /// Логика взаимодействия для App.xaml
    /// </summary>
    public partial class App : Application
    {
        public static FirebaseConfig config = new FirebaseConfig // Переменная для подключения к базе данных
        {
            AuthSecret = Environment.GetEnvironmentVariable("QUASAR_FIREBASE_AUTH_SECRET"),
            BasePath = Environment.GetEnvironmentVariable("QUASAR_FIREBASE_DATABASE_URL")
        };

        // метод проверки доступности к интернету с помощью открытия сайта google
        public static bool IsInternetAvailable()
        {
            try
            {
                using (var client = new System.Net.WebClient())
                {
                    using (var stream = client.OpenRead("http://www.google.com"))
                    {
                        return true;
                    }
                }
            }
            catch
            {
                return false;
            }
        }

        // Метод для хэширования данных
        public static string sha256(string randomString)
        {
            var crypt = new SHA256Managed();
            string hash = String.Empty;
            byte[] crypto = crypt.ComputeHash(Encoding.UTF8.GetBytes(randomString));
            foreach (byte theByte in crypto)
            {
                hash += theByte.ToString("x2");
            }
            return hash;
        }
    }
}
