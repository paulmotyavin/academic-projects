using FireSharp;
using System.Collections.Generic;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Input;

namespace Kvazar
{
    public partial class AuthWindow : Window // Окно авторизации
    {
        FirebaseClient client;
        Dictionary<string, LoginDetails> log;

        public AuthWindow()
        {
            InitializeComponent();
            client = new FirebaseClient(App.config);
            CheckSavedCredentials();
        }
        // метод проверки сохраненного входа с помощью настроек
        private void CheckSavedCredentials()
        {
            if (!string.IsNullOrEmpty(Properties.Settings.Default.loginUid))
            {
                OpenAdminWindow();
            }
        }
        // метод перетаскивания окна
        private void DragGrid_MouseDown(object sender, MouseButtonEventArgs e)
        {
            if (e.ChangedButton == MouseButton.Left) this.DragMove();
        }
        // метод скрытия окна
        private void HideBtn_MouseDown(object sender, MouseButtonEventArgs e)
        {
            this.WindowState = WindowState.Minimized;
        }
        // метод закрытия окна
        private void Image_MouseDown(object sender, MouseButtonEventArgs e)
        {
            this.Close();
        }
        // Метод обработки нажатия на кнопку входа
        private async void Button_Click(object sender, RoutedEventArgs e)
        {
            if (!string.IsNullOrEmpty(loginTbx.Text) && !string.IsNullOrEmpty(passwordTbx.Password))
            {
                if (App.IsInternetAvailable())
                {
                    await GetLoginDetailsFromFirebase();
                    CheckCredentials();
                }
                else new ConnectionDialog().ShowDialog();
            }
            else new MessageDialog("Поля должны быть заполнены").ShowDialog();
        }
        // получение информации из бд для авторизации
        private async Task GetLoginDetailsFromFirebase()
        {
            log = (await client.GetAsync("LoginDetails")).ResultAs<Dictionary<string, LoginDetails>>();
        }
        // авторизация (проверка данных с бд)
        private void CheckCredentials()
        {
            bool isLogged = false;
            foreach (var data in log)
            {
                if (data.Value.login == loginTbx.Text && data.Value.password == App.sha256(passwordTbx.Password) && data.Value.role == "Администратор")
                {
                    SetLoggedInUser(data.Value.uid);
                    OpenAdminWindow();
                    isLogged = true;
                    break;
                }
            }
            if (!isLogged) new MessageDialog("Неверный логин или пароль!").ShowDialog();
        }
        // Сохранение данных о входе
        private void SetLoggedInUser(string uid)
        {
            Properties.Settings.Default.loginUid = uid;
            Properties.Settings.Default.Save();
        }
        // Открытие окна администратора
        private void OpenAdminWindow()
        {
            AdminWindow admin = new AdminWindow();
            admin.Show();
            this.Close();
        }
    }
}
