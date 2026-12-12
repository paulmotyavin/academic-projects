using FireSharp;
using System.Collections.Generic;
using System.Linq;
using System.Windows;
using System.Windows.Controls;

namespace Kvazar
{
    public partial class ProfilePage : Page // Страница отображения профиля
    {
        AdminWindow adminWindow;
        FirebaseClient client;
        public ProfilePage(AdminWindow window)
        {
            InitializeComponent();
            adminWindow = window;
            client = new FirebaseClient(App.config);

            LoadProfile();
        }
        // Событие нажатия на кнопку для выхода из аккаунта
        private void ExitBtn_Click(object sender, RoutedEventArgs e)
        {
            Properties.Settings.Default.loginUid = "";
            Properties.Settings.Default.Save();
            AuthWindow auth = new AuthWindow();
            auth.Show();
            adminWindow.Close();
        }
        // Метод получения данных с БД и отображения на странице
        private async void LoadProfile()
        {
            if (App.IsInternetAvailable())
            {
                string uid = Properties.Settings.Default.loginUid;
                var users = (await client.GetAsync("Users")).ResultAs<Dictionary<string, Users>>();
                var user = users?.Values.FirstOrDefault(u => u.loginDetailsUid == uid);
                if (user != null)
                {
                    SurnameTb.Text = user.surname;
                    NameTb.Text = user.name;
                    NumberTb.Text = user.phone;
                    EmailTb.Text = user.email;
                    birthTb.Text = user.dateBirth;
                }
            } else new ConnectionDialog().ShowDialog();
        }
    }
}
