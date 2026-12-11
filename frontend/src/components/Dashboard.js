import React from 'react';
import { useTranslation } from 'react-i18next';

import WeatherForecast from './WeatherForecast';
import CropCalculator from './CropCalculator';
import SeasonalRecommendation from './SeasonalRecommendation';
import GPSLocation from './GPSLocation';
import MarketplaceGovtSale from './MarketplaceGovtSale';
import GovtStore from './GovtStore';
import PaymentLink from './PaymentLink';
import AnalyticsDashboard from './AnalyticsDashboard';
import Forum from './Forum';
import AdminStats from './AdminStats';
import DisasterReport from './DisasterReport';
import NotificationsFeed from './NotificationsFeed';
import AccountSettings from './AccountSettings';

export default function Dashboard() {
  const { t } = useTranslation();
  const farmerId = localStorage.getItem('farmerId');
  const farmerName = localStorage.getItem('fullName') || 'Farmer';

  return (
    <div className="app-container">
      <h2 style={{ color: '#1b5e20' }}>👋 {t('dashboard.welcome')}, {farmerName}</h2>

      <div className="grid-cards">
        <NotificationsFeed farmerId={farmerId} />
        <WeatherForecast />
        <GPSLocation farmerId={farmerId} />
        <CropCalculator />
        <SeasonalRecommendation />
        <MarketplaceGovtSale farmerId={farmerId} />
        <GovtStore farmerId={farmerId} />
        <DisasterReport farmerId={farmerId} />
        <PaymentLink farmerId={farmerId} />
        <AnalyticsDashboard />
        <Forum farmerId={farmerId} />
        <AccountSettings farmerId={farmerId} />
        <AdminStats />
      </div>
    </div>
  );
}
